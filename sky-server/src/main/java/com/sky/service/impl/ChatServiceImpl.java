package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.CacheControlEphemeral;
import com.anthropic.models.messages.ContentBlock;
import com.anthropic.models.messages.ContentBlockParam;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageParam;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.TextBlockParam;
import com.anthropic.models.messages.Tool;
import com.anthropic.models.messages.ToolResultBlockParam;
import com.anthropic.models.messages.ToolUseBlock;
import com.sky.constant.RedisConstant;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.exception.BusinessException;
import com.sky.result.PageResult;
import com.sky.service.ChatService;
import com.sky.service.OrderService;
import com.sky.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ChatServiceImpl implements ChatService {

    // Switch to "claude-opus-4-7" for harder reasoning tasks; haiku-4-5 is optimal
    // for this use case: low latency, high throughput, simple Q&A + tool calls
    private static final String MODEL = "claude-haiku-4-5";
    private static final long MAX_TOKENS = 1024L;
    private static final int MAX_TOOL_ITERATIONS = 5;

    private static final String HISTORY_KEY_PREFIX = "chat:history:";
    private static final int MAX_HISTORY_TURNS = 8;       // 8 user+assistant pairs = 16 messages
    private static final long HISTORY_TTL_SECONDS = 1800; // 30-minute session window

    private static final String SYSTEM_PROMPT =
        "You are a customer service agent for Sky Takeout, a food delivery platform. " +
        "Help users with: checking order status (ask for the order ID if not provided), " +
        "canceling orders (only pending-payment or unconfirmed orders can be canceled — " +
        "always confirm intent before calling cancel_order), " +
        "viewing recent order history, and checking whether the restaurant is open. " +
        "Respond in the same language the user writes in (Chinese or English). " +
        "Be concise and friendly. Use tools to retrieve real data rather than guessing.";

    private static final List<Tool> TOOL_DEFINITIONS = buildToolDefinitions();

    @Autowired
    private OrderService orderService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final AnthropicClient anthropicClient;

    public ChatServiceImpl() {
        // Reads ANTHROPIC_API_KEY from the environment automatically.
        // Set the env var before starting the application.
        this.anthropicClient = AnthropicOkHttpClient.fromEnv();
    }

    // ─── Public API ──────────────────────────────────────────────────────────

    @Override
    public String chat(Long userId, String userMessage) {
        if (!StringUtils.hasText(userMessage)) {
            throw new BusinessException("Message must not be empty");
        }
        List<MessageParam> messages = loadHistory(userId);
        messages.add(MessageParam.builder()
                .role(MessageParam.Role.USER)
                .content(userMessage)
                .build());

        String reply = runAgentLoop(messages);
        saveHistory(userId, userMessage, reply);
        return reply;
    }

    // ─── Agent Loop ──────────────────────────────────────────────────────────

    /**
     * Manual tool-use loop.
     *
     * Why manual instead of BetaToolRunner: we need Spring-managed services
     * inside each tool (OrderService, RedisTemplate). The manual loop keeps
     * tool execution inside Spring's IoC container with no static registries.
     *
     * Flow per iteration:
     *   1. Call Claude with the current message list + tool definitions
     *   2. If stop_reason == tool_use  → execute tools, append results, repeat
     *   3. Otherwise                   → return the final text
     */
    private String runAgentLoop(List<MessageParam> messages) {
        List<MessageParam> loopMessages = new ArrayList<>(messages);

        for (int i = 0; i < MAX_TOOL_ITERATIONS; i++) {
            MessageCreateParams.Builder builder = MessageCreateParams.builder()
                    .model(MODEL)
                    .maxTokens(MAX_TOKENS)
                    // Cache the stable system prompt — the TTL won't fire below the
                    // haiku minimum (2048 tokens), but the marker is here for when
                    // the prompt grows (e.g., injecting live menu data).
                    .systemOfTextBlockParams(Collections.singletonList(
                            TextBlockParam.builder()
                                    .text(SYSTEM_PROMPT)
                                    .cacheControl(CacheControlEphemeral.builder().build())
                                    .build()))
                    .messages(loopMessages);
            TOOL_DEFINITIONS.forEach(builder::addTool);

            Message response = anthropicClient.messages().create(builder.build());
            StopReason stopReason = response.stopReason().orElse(null);

            if (!StopReason.TOOL_USE.equals(stopReason)) {
                // end_turn, max_tokens, refusal, ... — return whatever text we got
                return extractText(response.content());
            }

            // Echo the full assistant content (text + tool_use blocks) back as
            // an assistant message — required by the Anthropic API.
            loopMessages.add(MessageParam.builder()
                    .role(MessageParam.Role.ASSISTANT)
                    .contentOfBlockParams(response.content().stream()
                            .map(ContentBlock::toParam)
                            .collect(Collectors.toList()))
                    .build());

            // Execute each tool and collect results.
            List<ContentBlockParam> toolResults = new ArrayList<>();
            for (ContentBlock block : response.content()) {
                Optional<ToolUseBlock> toolUse = block.toolUse();
                if (!toolUse.isPresent()) {
                    continue;
                }
                ToolUseBlock tu = toolUse.get();
                log.info("Executing tool '{}' with input: {}", tu.name(), tu._input());
                String result = dispatchTool(tu.name(), tu._input());
                toolResults.add(ContentBlockParam.ofToolResult(
                        ToolResultBlockParam.builder()
                                .toolUseId(tu.id())
                                .content(result)
                                .build()));
            }
            loopMessages.add(MessageParam.builder()
                    .role(MessageParam.Role.USER)
                    .contentOfBlockParams(toolResults)
                    .build());
        }

        log.warn("Agent loop hit MAX_TOOL_ITERATIONS ({}) without reaching end_turn", MAX_TOOL_ITERATIONS);
        return "I'm sorry, I wasn't able to complete your request. Please try again.";
    }

    private String extractText(List<ContentBlock> blocks) {
        return blocks.stream()
                .map(ContentBlock::text)
                .filter(Optional::isPresent)
                .map(t -> t.get().text())
                .collect(Collectors.joining());
    }

    // ─── Tool Dispatch ───────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private String dispatchTool(String toolName, JsonValue rawInput) {
        Map<String, Object> input;
        try {
            input = rawInput.convert(Map.class);
        } catch (Exception e) {
            input = null;
        }
        if (input == null) {
            input = Collections.emptyMap();
        }

        switch (toolName) {
            case "get_order_status": {
                Long orderId = toLong(input.get("order_id"));
                return orderId == null ? "Missing or invalid order_id." : getOrderStatus(orderId);
            }
            case "cancel_order": {
                Long orderId = toLong(input.get("order_id"));
                return orderId == null ? "Missing or invalid order_id." : cancelOrder(orderId);
            }
            case "get_recent_orders":
                return getRecentOrders();
            case "get_shop_status":
                return getShopStatus();
            default:
                return "Unknown tool: " + toolName;
        }
    }

    private static Long toLong(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong(((String) value).trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    // ─── Tool Implementations ────────────────────────────────────────────────
    // Each method calls the same OrderService layer that the REST controllers
    // use, so access-control (order ownership checks) is automatically enforced.

    private String getOrderStatus(Long orderId) {
        try {
            OrderVO order = orderService.getUserOrderDetail(orderId);
            return String.format(
                    "Order #%s | Status: %s | Total: ¥%.2f | Placed: %s | Items: %s",
                    order.getNumber(),
                    statusLabel(order.getStatus()),
                    order.getAmount(),
                    order.getOrderTime(),
                    formatItems(order.getOrderDetailList()));
        } catch (Exception e) {
            log.warn("get_order_status failed for orderId={}: {}", orderId, e.getMessage());
            return "Could not retrieve order details: " + e.getMessage();
        }
    }

    private String cancelOrder(Long orderId) {
        try {
            orderService.userCancelOrder(orderId);
            return "Order " + orderId + " has been successfully canceled.";
        } catch (Exception e) {
            log.warn("cancel_order failed for orderId={}: {}", orderId, e.getMessage());
            return "Cannot cancel order: " + e.getMessage();
        }
    }

    private String getRecentOrders() {
        try {
            OrdersPageQueryDTO dto = new OrdersPageQueryDTO();
            dto.setPage(1);
            dto.setPageSize(5);
            // OrderService.getHistoryOrders scopes the query to the current user
            PageResult<OrderVO> result = orderService.getHistoryOrders(dto);
            if (result.getRecords().isEmpty()) {
                return "No orders found.";
            }
            return result.getRecords().stream()
                    .map(o -> String.format("#%s (id %d) [%s] ¥%.2f — %s",
                            o.getNumber(),
                            o.getId(),
                            statusLabel(o.getStatus()),
                            o.getAmount(),
                            o.getOrderTime()))
                    .collect(Collectors.joining("\n"));
        } catch (Exception e) {
            log.warn("get_recent_orders failed: {}", e.getMessage());
            return "Could not retrieve order history: " + e.getMessage();
        }
    }

    private String getShopStatus() {
        Integer status = (Integer) redisTemplate.opsForValue().get(RedisConstant.SHOP_STATUS_KEY);
        return (status != null && status == 1)
                ? "The restaurant is currently OPEN and accepting orders."
                : "The restaurant is currently CLOSED and not accepting new orders.";
    }

    // ─── Tool Definitions ────────────────────────────────────────────────────

    private static Map<String, Object> integerProperty(String description) {
        Map<String, Object> property = new HashMap<>();
        property.put("type", "integer");
        property.put("description", description);
        return property;
    }

    private static List<Tool> buildToolDefinitions() {
        return Arrays.asList(
                Tool.builder()
                        .name("get_order_status")
                        .description("Get the current status and details of a specific order by its ID. " +
                                "Returns status, item list, total amount, and order time.")
                        .inputSchema(Tool.InputSchema.builder()
                                .properties(Tool.InputSchema.Properties.builder()
                                        .putAdditionalProperty("order_id", JsonValue.from(
                                                integerProperty("The numeric order ID to look up")))
                                        .build())
                                .required(Collections.singletonList("order_id"))
                                .build())
                        .build(),
                Tool.builder()
                        .name("cancel_order")
                        .description("Cancel an order. Only succeeds for orders in " +
                                "'pending payment' or 'awaiting confirmation' status. " +
                                "Returns a success message or an error explaining why cancellation failed.")
                        .inputSchema(Tool.InputSchema.builder()
                                .properties(Tool.InputSchema.Properties.builder()
                                        .putAdditionalProperty("order_id", JsonValue.from(
                                                integerProperty("The numeric order ID to cancel")))
                                        .build())
                                .required(Collections.singletonList("order_id"))
                                .build())
                        .build(),
                Tool.builder()
                        .name("get_recent_orders")
                        .description("Retrieve the user's 5 most recent orders with ID, status and amount.")
                        .inputSchema(Tool.InputSchema.builder()
                                .properties(Tool.InputSchema.Properties.builder().build())
                                .build())
                        .build(),
                Tool.builder()
                        .name("get_shop_status")
                        .description("Check whether the restaurant is currently open or closed.")
                        .inputSchema(Tool.InputSchema.builder()
                                .properties(Tool.InputSchema.Properties.builder().build())
                                .build())
                        .build()
        );
    }

    // ─── Conversation History (Redis) ─────────────────────────────────────────

    private List<MessageParam> loadHistory(Long userId) {
        String key = HISTORY_KEY_PREFIX + userId;
        String json = (String) redisTemplate.opsForValue().get(key);
        if (json == null) return new ArrayList<>();

        JSONArray array = JSON.parseArray(json);
        List<MessageParam> params = new ArrayList<>();
        for (int i = 0; i < array.size(); i++) {
            JSONObject obj = array.getJSONObject(i);
            MessageParam.Role role = "user".equals(obj.getString("role"))
                    ? MessageParam.Role.USER
                    : MessageParam.Role.ASSISTANT;
            params.add(MessageParam.builder()
                    .role(role)
                    .content(obj.getString("content"))
                    .build());
        }
        return params;
    }

    /**
     * Save only the final user message and final assistant text to Redis.
     * Intermediate tool-use rounds are not persisted — they are ephemeral
     * within a single turn and would bloat the history without adding context.
     */
    private void saveHistory(Long userId, String userMessage, String assistantReply) {
        String key = HISTORY_KEY_PREFIX + userId;
        JSONArray history = new JSONArray();
        String existing = (String) redisTemplate.opsForValue().get(key);
        if (existing != null) {
            history = JSON.parseArray(existing);
        }

        history.add(new JSONObject()
                .fluentPut("role", "user")
                .fluentPut("content", userMessage));
        history.add(new JSONObject()
                .fluentPut("role", "assistant")
                // The API rejects empty assistant turns, so never persist one
                .fluentPut("content", StringUtils.hasText(assistantReply) ? assistantReply : "…"));

        // Rolling window: drop oldest turns when limit is exceeded
        while (history.size() > MAX_HISTORY_TURNS * 2) {
            history.remove(0);
        }

        redisTemplate.opsForValue().set(key, history.toJSONString(), HISTORY_TTL_SECONDS, TimeUnit.SECONDS);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private String statusLabel(Integer status) {
        if (status == null) return "Unknown";
        // Orders.* are boxed Integers (not compile-time constants), so they
        // can't be used as switch labels — compare with equals instead.
        if (Objects.equals(status, Orders.PENDING_PAYMENT)) return "Pending Payment";
        if (Objects.equals(status, Orders.TO_BE_CONFIRMED)) return "Awaiting Confirmation";
        if (Objects.equals(status, Orders.CONFIRMED)) return "Confirmed";
        if (Objects.equals(status, Orders.DELIVERY_IN_PROGRESS)) return "Out for Delivery";
        if (Objects.equals(status, Orders.COMPLETED)) return "Completed";
        if (Objects.equals(status, Orders.CANCELLED)) return "Cancelled";
        return "Unknown (" + status + ")";
    }

    private String formatItems(List<OrderDetail> details) {
        if (details == null || details.isEmpty()) return "N/A";
        return details.stream()
                .map(d -> d.getName() + " ×" + d.getNumber())
                .collect(Collectors.joining(", "));
    }
}

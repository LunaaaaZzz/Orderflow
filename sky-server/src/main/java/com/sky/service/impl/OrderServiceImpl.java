package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.RedisConstant;
import com.sky.context.BaseContext;
import com.sky.dto.*;
import com.sky.entity.*;
import com.sky.enums.OrderEvent;
import com.sky.enums.OrderStatus;
import com.sky.exception.BusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.*;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.service.state.OrderStateContext;
import com.sky.utils.DistanceUtil;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import com.sky.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.support.DefaultStateMachineContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private AddressMapper addressMapper;

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private StateMachineFactory<OrderStatus, OrderEvent> stateMachineFactory;

    @Autowired
    private OrderStateContext orderStateContext;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetMealMapper setMealMapper;

    @Autowired
    private DistanceUtil distanceUtil;

    @Value("${sky.shop.limit-distance}")
    private Double limitDistance;

    @Autowired
    private WebSocketServer webSocketServer;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {

        Long userId = BaseContext.getCurrentId();
        // Get the delivery address by the address id of the order
        AddressBook address = addressMapper.getAddressById(userId, ordersSubmitDTO.getAddressBookId());
        if (address == null) {
            throw new BusinessException("Address does not exist");
        }

        // Check whether the shopping cart is empty
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.listShoppingCart(userId);
        if (CollectionUtils.isEmpty(shoppingCartList)) {
            throw new BusinessException("Shopping cart is empty, cannot place order");
        }

        // Check whether the address is within the delivery range
        Double distance = distanceUtil.getDistance(address.detailedAddress());
        if (distance > limitDistance) {
            throw new OrderBusinessException("Order failed, out of delivery range");
        }

        Integer shopStatus = (Integer) redisTemplate.opsForValue().get(RedisConstant.SHOP_STATUS_KEY);
        if (shopStatus != null && shopStatus == 0){
            throw new OrderBusinessException("Order failed, the shop is closed");
        }

        // Create the order object
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        // Set consignee name
        orders.setConsignee(address.getConsignee());
        // Set consignee phone
        orders.setPhone(address.getPhone());
        // Set consignee address
        orders.setAddress(address.getProvinceName() + address.getCityName() + address.getDistrictName() + address.getDetail());
        // Set user ID
        orders.setUserId(userId);
        // Set order number
        String orderNumber = createOrderNumber(userId);
        orders.setNumber(orderNumber);
        // Set order time
        LocalDateTime orderTime = LocalDateTime.now();
        orders.setOrderTime(orderTime);
        // Set order total amount
        BigDecimal orderAmount = countAmount(shoppingCartList)
                .add(BigDecimal.valueOf(ordersSubmitDTO.getPackAmount()))
                .add(BigDecimal.valueOf(6));
        orders.setAmount(orderAmount);

        // Insert into the orders table
        orderMapper.insert(orders);

        // Insert the cart items into the order detail table
        insertOrderDetail(shoppingCartList, orders.getId());

        // Clear cart
        shoppingCartMapper.clearShoppingCart(userId);

        // Build and return the OrderSubmitVO
        return OrderSubmitVO.builder()
                .id(orders.getId())
                .orderAmount(orderAmount)
                .orderNumber(orderNumber)
                .orderTime(orderTime)
                .build();
    }

    private void insertOrderDetail(List<ShoppingCart> shoppingCartList, Long orderId) {
        List<OrderDetail> orderDetailList = shoppingCartList.stream().map(shoppingCart -> {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(shoppingCart, orderDetail);
            orderDetail.setOrderId(orderId);
            return orderDetail;
        }).collect(Collectors.toList());
        orderDetailMapper.insertBatch(orderDetailList);
    }

    private String createOrderNumber(Long userId) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        String timestamp = sdf.format(new Date());
        int randomNum = new Random().nextInt(900) + 100; // 100-999 three-digit random number
        return timestamp + userId.toString() + randomNum;
    }

    private BigDecimal countAmount(List<ShoppingCart> shoppingCartList) {
        return shoppingCartList.stream()
                .reduce(new BigDecimal("0"),  // identity
                        (subtotal, cart) -> subtotal.add(cart.getAmount().multiply(BigDecimal.valueOf(cart.getNumber()))), // accumulator
                        BigDecimal::add);  // combiner, not important for sequential streams
    }

    /**
     * Order payment
     *
     * @param ordersPaymentDTO
     * @return
     */
    public void payment(OrdersPaymentDTO ordersPaymentDTO) {
        // Current logged-in user id
        Long userId = BaseContext.getCurrentId();
        Orders order = orderMapper.getOrderByOrderNumber(userId, ordersPaymentDTO.getOrderNumber());
        if (order == null) {
            throw new OrderBusinessException("Order does not exist");
        }

        // After finding the order, check that its status is pending payment, via the state machine
        // Get the state machine
        StateMachine<OrderStatus, OrderEvent> stateMachine = buildOrderStateMachine(order);

        orderStateContext.pay(order, stateMachine);

        // No merchant account, so the code below is disabled and the payment-success method is called directly
//        User user = userMapper.getById(userId);
//
//        //Call the WeChat Pay API to create a prepay transaction
//        JSONObject jsonObject = weChatPayUtil.pay(
//                ordersPaymentDTO.getOrderNumber(), //Merchant order number
//                new BigDecimal(0.01), //Payment amount, in yuan
//                "Sky Takeout order", //Product description
//                user.getOpenid() //WeChat user openid
//        );
//
//        if (jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")) {
//            throw new OrderBusinessException("This order has already been paid");
//        }
//
//        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
//        vo.setPackageStr(jsonObject.getString("package"));
    }

    @Override
    public PageResult<OrderVO> getHistoryOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        // Customers can only query their own orders: ignore the userId sent by the client to prevent viewing other users orders
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        Page<OrderVO> orderVOPage = PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize())
                .doSelectPage(() -> orderMapper.getHistoryOrders(ordersPageQueryDTO));
        return new PageResult<>(orderVOPage.getTotal(), orderVOPage.getResult(), orderVOPage.getPageSize(), orderVOPage.getPageNum());
    }

    @Override
    public OrderVO getUserOrderDetail(Long id) {
        Long userId = BaseContext.getCurrentId();
        Orders order = orderMapper.getOrderByOrderIdAndUserId(userId, id);
        if (order == null) {
            throw new OrderBusinessException("Order does not exist");
        }
        List<OrderDetail> orderDetailList = orderDetailMapper.getOrderDetailByOrderId(id);
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(order, orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        return orderVO;
    }

    @Override
    public void repeatOrder(Long id) {
        // Can only reorder your own orders
        Orders order = orderMapper.getOrderByOrderIdAndUserId(BaseContext.getCurrentId(), id);
        if (order == null) {
            throw new OrderBusinessException("Order does not exist");
        }
        List<OrderDetail> orderDetailList = orderDetailMapper.getOrderDetailByOrderId(id);
        if (CollectionUtils.isEmpty(orderDetailList)) {
            throw new OrderBusinessException("Order does not exist");
        }

        // If it exists, add the items back to the cart, checking whether each dish or set meal still exists and is on sale
        // The same dish can appear several times with different flavors, so deduplicate with a Set before comparing with the on-sale list
        Set<Long> dishIdSet = new HashSet<>();
        Set<Long> setmealIdSet = new HashSet<>();
        for (OrderDetail orderDetail : orderDetailList) {
            Long dishId = orderDetail.getDishId();
            if (dishId != null) {
                dishIdSet.add(dishId);
            } else {
                setmealIdSet.add(orderDetail.getSetmealId());
            }
        }
        List<Long> sellingDishIds = new ArrayList<>();
        List<Long> sellingSetMealIds = new ArrayList<>();
        if (!CollectionUtils.isEmpty(dishIdSet)) {  // No dishes, no need to query the database
            sellingDishIds = dishMapper.getSellingDishListByIds(new ArrayList<>(dishIdSet));
        }
        if (!CollectionUtils.isEmpty(setmealIdSet)) {  // No set meals, no need to query the database
            sellingSetMealIds = setMealMapper.getSellingSetMealByIds(new ArrayList<>(setmealIdSet));
        }

        if (sellingDishIds.size() != dishIdSet.size() || sellingSetMealIds.size() != setmealIdSet.size()) {
            throw new OrderBusinessException("Some dishes or set meals are no longer on sale, cannot recreate the cart");
        }

        List<ShoppingCart> shoppingCartList = new ArrayList<>();
        for (OrderDetail orderDetail : orderDetailList) {
            ShoppingCart shoppingCart = new ShoppingCart();
            BeanUtils.copyProperties(orderDetail, shoppingCart);
            shoppingCart.setId(null);
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCart.setUserId(BaseContext.getCurrentId());
            shoppingCartList.add(shoppingCart);
        }
        shoppingCartMapper.saveItemBatch(shoppingCartList);
    }

    @Override
    public void userCancelOrder(Long id) {
        // Involves a status transition, so use the state machine
        Long userId = BaseContext.getCurrentId();
        Orders order = orderMapper.getOrderByOrderIdAndUserId(userId, id);
        if (order == null) {
            throw new OrderBusinessException("Order does not exist");
        }

//        Integer orderStatus = order.getStatus();
//        if (
//                !Objects.equals(orderStatus, Orders.PENDING_PAYMENT)
//                && !Objects.equals(orderStatus, Orders.TO_BE_CONFIRMED)
//                && !Objects.equals(orderStatus, Orders.CANCELLED)
//        ) {
//            throw new OrderBusinessException("The current order status does not allow customer cancellation");
//        }
        // Create the state machine
        StateMachine<OrderStatus, OrderEvent> stateMachine = buildOrderStateMachine(order);
        orderStateContext.userCancel(order, stateMachine);  // admin and customer cancellation are separate methods, so no status check is needed here
    }

    @Override
    public PageResult<OrderVO> getOrderListByCondition(OrdersPageQueryDTO ordersPageQueryDTO) {
        Page<OrderVO> orderVOPage = PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize())
                .doSelectPage(() -> orderMapper.getHistoryOrders(ordersPageQueryDTO));

        // Dish info must be added
        List<OrderVO> voList = orderVOPage.getResult();
        voList.forEach(orderVO -> {
            List<OrderDetail> orderDetailList = orderVO.getOrderDetailList();
            StringBuilder orderDishes = new StringBuilder();
            for (OrderDetail detail : orderDetailList) {
                orderDishes.append(detail.getName())
                        .append("*")
                        .append(detail.getNumber())
                        .append(";");
            }
            orderVO.setOrderDishes(orderDishes.toString());
        });

        return new PageResult<>(orderVOPage.getTotal(), orderVOPage.getResult(), orderVOPage.getPageSize(), orderVOPage.getPageNum());
    }

    @Override
    public OrderVO getOrderDetail(Long id) {
        Orders order = orderMapper.getOrderByOrderId(id);
        if (order == null) {
            throw new OrderBusinessException("Order does not exist");
        }
        List<OrderDetail> orderDetailList = orderDetailMapper.getOrderDetailByOrderId(id);
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(order, orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        return orderVO;
    }

    @Override
    public void confirmOrder(Long id) {
        Orders order = orderMapper.getOrderByOrderId(id);
        if (order == null) {
            throw new OrderBusinessException("Order does not exist");
        }
        // Create the state machine
        StateMachine<OrderStatus, OrderEvent> stateMachine = buildOrderStateMachine(order);
        orderStateContext.confirmOrder(order, stateMachine);
    }

    @Override
    public OrderStatisticsVO statistics() {
        return orderMapper.statistics();
    }

    @Override
    public void rejectOrder(OrdersRejectionDTO ordersRejectionDTO) {
        Orders order = orderMapper.getOrderByOrderId(ordersRejectionDTO.getId());
        if (order == null) {
            throw new OrderBusinessException("Order does not exist");
        }
        // Create the state machine
        StateMachine<OrderStatus, OrderEvent> stateMachine = buildOrderStateMachine(order);
        orderStateContext.adminCancel(order, stateMachine, ordersRejectionDTO.getRejectionReason());
    }

    @Override
    public void adminCancelOrder(OrdersCancelDTO ordersCancelDTO) {
        Orders order = orderMapper.getOrderByOrderId(ordersCancelDTO.getId());
        if (order == null) {
            throw new OrderBusinessException("Order does not exist");
        }
        // Create the state machine
        StateMachine<OrderStatus, OrderEvent> stateMachine = buildOrderStateMachine(order);
        orderStateContext.adminCancel(order, stateMachine, ordersCancelDTO.getCancelReason());
    }

    @Override
    public void deliveryOrder(Long id) {
        Orders order = orderMapper.getOrderByOrderId(id);
        if (order == null) {
            throw new OrderBusinessException("Order does not exist");
        }
        // Create the state machine
        StateMachine<OrderStatus, OrderEvent> stateMachine = buildOrderStateMachine(order);
        orderStateContext.delivery(order, stateMachine);
    }

    @Override
    public void completeOrder(Long id) {
        Orders order = orderMapper.getOrderByOrderId(id);
        if (order == null) {
            throw new OrderBusinessException("Order does not exist");
        }
        // Create the state machine
        StateMachine<OrderStatus, OrderEvent> stateMachine = buildOrderStateMachine(order);
        orderStateContext.complete(order, stateMachine);
    }

    @Override
    public void remindOrder(Long id) {
        // Can only remind about your own orders
        Orders order = orderMapper.getOrderByOrderIdAndUserId(BaseContext.getCurrentId(), id);
        if (order == null) {
            throw new OrderBusinessException("Order does not exist");
        }

        if (!Objects.equals(order.getStatus(), Orders.TO_BE_CONFIRMED)) {
            throw new OrderBusinessException("The current order status does not allow reminders");
        }

        // Send a WebSocket notification
        Map<String, Object> message = new HashMap<>();
        message.put("type", 2);
        message.put("orderId", order.getId());
        message.put("content", "Order number: " + order.getNumber());

        webSocketServer.sendToAllClient(JSON.toJSONString(message));
    }

    private StateMachine<OrderStatus, OrderEvent> buildOrderStateMachine(Orders order) {
        // Get a new state machine instance
        StateMachine<OrderStatus, OrderEvent> stateMachine = stateMachineFactory.getStateMachine(order.getNumber());
        // Stop it first, then reset its state to the current order status
        stateMachine.stopReactively().block();
        stateMachine.getStateMachineAccessor()
                .doWithAllRegions(access -> access.resetStateMachineReactively(
                        new DefaultStateMachineContext<>(OrderStatus.fromState(order.getStatus()), null, null, null)
                ).block());
        stateMachine.startReactively().block();
        return stateMachine;
    }

}

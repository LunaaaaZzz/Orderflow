package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.dto.ChatMessageDTO;
import com.sky.result.Result;
import com.sky.service.ChatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/chat")
@Slf4j
@Api(tags = "Customer Service Chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping
    @ApiOperation("Send a message to the AI customer service agent")
    public Result<String> chat(@RequestBody ChatMessageDTO chatMessageDTO) {
        Long userId = BaseContext.getCurrentId();
        log.info("Chat request from user {}: {}", userId, chatMessageDTO.getMessage());
        String reply = chatService.chat(userId, chatMessageDTO.getMessage());
        return Result.success(reply);
    }
}

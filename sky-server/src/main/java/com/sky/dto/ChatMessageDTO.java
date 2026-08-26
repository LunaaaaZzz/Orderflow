package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class ChatMessageDTO implements Serializable {
    private String message;
}

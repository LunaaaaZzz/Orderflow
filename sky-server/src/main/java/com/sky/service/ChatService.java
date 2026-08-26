package com.sky.service;

public interface ChatService {
    /**
     * Process a user chat message through the AI agent.
     * The agent has tools wired to the order service layer:
     * get_order_status, cancel_order, get_recent_orders, get_shop_status.
     * Conversation context is persisted in Redis per user.
     */
    String chat(Long userId, String message);
}

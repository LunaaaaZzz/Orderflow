package com.sky.enums;

import java.util.HashMap;
import java.util.Map;

public enum OrderStatus {
    PENDING_PAYMENT(1),  // Pending payment
    TO_BE_CONFIRMED(2),  // Awaiting confirmation
    CONFIRMED(3),  // Confirmed
    DELIVERY_IN_PROGRESS(4),  // Out for delivery
    COMPLETED(5),  // Completed
    CANCELLED(6);  // Cancelled

    private static final Map<Integer, OrderStatus> STATE_MAP = new HashMap<>();

    static {
        for (OrderStatus orderStatus : OrderStatus.values()) {
            STATE_MAP.put(orderStatus.getState(), orderStatus);
        }
    }

    private final Integer state;

    OrderStatus(Integer state) {
        this.state = state;
    }

    public Integer getState() {
        return state;
    }

    public static OrderStatus fromState(Integer state) {
        return STATE_MAP.get(state);
    }
}

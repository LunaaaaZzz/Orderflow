package com.sky.enums;

public enum OrderEvent {
    PAY,  // Pay
    CONFIRMED,  // Accept order
    DELIVERY,  // Deliver
    RECEIVE,  // Confirm receipt
    USER_CANCEL,  // Cancelled by user
    ADMIN_CANCEL // Cancelled by admin
}

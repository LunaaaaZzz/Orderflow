package com.sky.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Order
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Orders implements Serializable {

    /**
     * Order status: 1 pending payment, 2 awaiting confirmation, 3 confirmed, 4 out for delivery, 5 completed, 6 cancelled
     */
    public static final Integer PENDING_PAYMENT = 1;
    public static final Integer TO_BE_CONFIRMED = 2;
    public static final Integer CONFIRMED = 3;
    public static final Integer DELIVERY_IN_PROGRESS = 4;
    public static final Integer COMPLETED = 5;
    public static final Integer CANCELLED = 6;

    /**
     * Payment status: 0 unpaid, 1 paid, 2 refunded
     */
    public static final Integer UN_PAID = 0;
    public static final Integer PAID = 1;
    public static final Integer REFUND = 2;

    private static final long serialVersionUID = 1L;

    private Long id;

    //Order number
    private String number;

    //Order status: 1 pending payment, 2 awaiting confirmation, 3 confirmed, 4 out for delivery, 5 completed, 6 cancelled, 7 refunded
    private Integer status;

    //Ordering user id
    private Long userId;

    //Address id
    private Long addressBookId;

    //Order time
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderTime;

    //Checkout time
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime checkoutTime;

    //Payment method: 1 WeChat, 2 Alipay
    private Integer payMethod;

    //Payment status: 0 unpaid, 1 paid, 2 refunded
    private Integer payStatus;

    //Amount received
    private BigDecimal amount;

    //Remark
    private String remark;

    //Username
    private String userName;

    //Phone number
    private String phone;

    //Address
    private String address;

    //Consignee
    private String consignee;

    //Order cancellation reason
    private String cancelReason;

    //Order rejection reason
    private String rejectionReason;

    //Order cancellation time
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime cancelTime;

    //Estimated delivery time
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime estimatedDeliveryTime;

    //Delivery status: 1 deliver now, 0 choose a specific time
    private Integer deliveryStatus;

    //Delivery time
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryTime;

    //Packaging fee
    private int packAmount;

    //Tableware count
    private int tablewareNumber;

    //Tableware status: 1 based on meal size, 0 choose a specific count
    private Integer tablewareStatus;
}

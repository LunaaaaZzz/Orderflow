package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Order overview data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderOverViewVO implements Serializable {
    //Awaiting confirmation
    private Integer waitingOrders;

    //Awaiting delivery
    private Integer deliveredOrders;

    //Completed
    private Integer completedOrders;

    //Cancelled
    private Integer cancelledOrders;

    //All orders
    private Integer allOrders;
}

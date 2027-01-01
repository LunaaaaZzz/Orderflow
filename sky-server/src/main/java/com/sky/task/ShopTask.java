package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class ShopTask {

    @Autowired
    private OrderMapper orderMapper;

    // Every minute, find orders whose payment has timed out
    @Scheduled(cron = "0 * * * * ?")
    public void dealWithTimeoutOrder() {
        log.info("Scheduled handling of payment-timeout orders");
        List<Orders> orders = orderMapper.findTimeoutOrders();
        if (!CollectionUtils.isEmpty(orders)) {
            for (Orders order : orders) {
                order.setStatus(Orders.CANCELLED);
                order.setCancelTime(LocalDateTime.now());
                order.setCancelReason("Payment timed out, order cancelled");
            }
            orders.forEach(orderMapper::update);
        }
    }

    // Every day at 1 a.m., check for orders still out for delivery
    @Scheduled(cron = "0 0 1 * * ?")
    public void checkDeliveringOrders() {
        log.info("Scheduled handling of orders out for delivery");
        List<Orders> orders = orderMapper.existsOrdersWithStatus();
        if (!CollectionUtils.isEmpty(orders)) {
            for (Orders order : orders) {
                order.setStatus(Orders.COMPLETED);
                order.setDeliveryTime(LocalDateTime.now());
            }
            orders.forEach(orderMapper::update);
        }
    }
}

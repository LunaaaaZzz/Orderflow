package com.sky.service.state;

import com.sky.entity.Orders;
import com.sky.enums.OrderEvent;
import com.sky.enums.OrderStatus;
import com.sky.exception.OrderBusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.statemachine.StateMachine;
import org.springframework.stereotype.Service;

/**
 * Dispatches to the state handler for the current order status.
 * This class is a singleton bean, so it must not store any per-request fields (order / stateMachine);
 * otherwise concurrent requests would overwrite each other and act on the wrong order. All context is passed in as method parameters.
 */
@Service
public class OrderStateContext {

    @Autowired
    private PendingPaymentState pendingPaymentState;
    @Autowired
    private ToBeConfirmedState toBeConfirmedState;
    @Autowired
    private ConfirmedState confirmedState;
    @Autowired
    private CanceledState canceledState;
    @Autowired
    private DeliveryState deliveryState;
    @Autowired
    private CompleteState completeState;

    private IOrderState<OrderStatus, OrderEvent> resolve(Orders order) {
        OrderStatus orderStatus = OrderStatus.fromState(order.getStatus());
        if (orderStatus == null) {
            throw new OrderBusinessException("Unknown order status");
        }
        switch (orderStatus) {
            case PENDING_PAYMENT: // Pending payment state
                return pendingPaymentState;  // Note: if these were created with new, none of their dependencies would be injected
            case TO_BE_CONFIRMED: // Awaiting confirmation state
                return toBeConfirmedState;
            case CONFIRMED: // Confirmed state
                return confirmedState;
            case DELIVERY_IN_PROGRESS: // Out for delivery state
                return deliveryState;
            case COMPLETED: // Completed state
                return completeState;
            case CANCELLED: // Cancelled state
                return canceledState;
            default:
                throw new OrderBusinessException("Unknown order status");
        }
    }

    public void pay(Orders order, StateMachine<OrderStatus, OrderEvent> stateMachine) {
        resolve(order).pay(order, stateMachine);
    }

    public void userCancel(Orders order, StateMachine<OrderStatus, OrderEvent> stateMachine) {
        resolve(order).userCancel(order, stateMachine);
    }

    public void confirmOrder(Orders order, StateMachine<OrderStatus, OrderEvent> stateMachine) {
        resolve(order).confirmOrder(order, stateMachine);
    }

    public void adminCancel(Orders order, StateMachine<OrderStatus, OrderEvent> stateMachine, String cancelReason) {
        resolve(order).adminCancel(order, stateMachine, cancelReason);
    }

    public void delivery(Orders order, StateMachine<OrderStatus, OrderEvent> stateMachine) {
        resolve(order).delivery(order, stateMachine);
    }

    public void complete(Orders order, StateMachine<OrderStatus, OrderEvent> stateMachine) {
        resolve(order).complete(order, stateMachine);
    }
}

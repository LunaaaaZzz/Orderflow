package com.sky.config;

import com.sky.enums.OrderEvent;
import com.sky.enums.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.listener.StateMachineListenerAdapter;
import org.springframework.statemachine.state.State;

import java.util.EnumSet;

@Configuration
@EnableStateMachineFactory
@Slf4j
public class OrderStateMachineConfig extends EnumStateMachineConfigurerAdapter<OrderStatus, OrderEvent> {
    @Override
    public void configure(StateMachineStateConfigurer<OrderStatus, OrderEvent> states) throws Exception {
        states.withStates()
                .initial(OrderStatus.PENDING_PAYMENT)  // Initialize state machine states
                .states(EnumSet.allOf(OrderStatus.class));  // Pass in all possible enum values
    }

    @Override
    // List every valid transition; do not add invalid ones
    public void configure(StateMachineTransitionConfigurer<OrderStatus, OrderEvent> transitions) throws Exception {
        transitions.withExternal()
                .source(OrderStatus.PENDING_PAYMENT).target(OrderStatus.TO_BE_CONFIRMED).event(OrderEvent.PAY)  // Pending payment -> awaiting confirmation
                .and()
                .withExternal()
                .source(OrderStatus.PENDING_PAYMENT).target(OrderStatus.CANCELLED).event(OrderEvent.USER_CANCEL) // Pending payment -> cancelled
                .and()
                .withExternal()
                .source(OrderStatus.PENDING_PAYMENT).target(OrderStatus.CANCELLED).event(OrderEvent.ADMIN_CANCEL) // Pending payment -> cancelled (admin)
                .and()
                .withExternal()
                .source(OrderStatus.TO_BE_CONFIRMED).target(OrderStatus.CONFIRMED).event(OrderEvent.CONFIRMED) // Awaiting confirmation -> confirmed
                .and()
                .withExternal()
                .source(OrderStatus.TO_BE_CONFIRMED).target(OrderStatus.CANCELLED).event(OrderEvent.USER_CANCEL) // Awaiting confirmation -> cancelled
                .and()
                .withExternal()
                .source(OrderStatus.TO_BE_CONFIRMED).target(OrderStatus.CANCELLED).event(OrderEvent.ADMIN_CANCEL) // Awaiting confirmation -> cancelled (admin)
                .and()
                .withExternal()
                .source(OrderStatus.CONFIRMED).target(OrderStatus.DELIVERY_IN_PROGRESS).event(OrderEvent.DELIVERY) // Confirmed -> out for delivery
                .and()
                .withExternal()
                .source(OrderStatus.CONFIRMED).target(OrderStatus.CANCELLED).event(OrderEvent.ADMIN_CANCEL) // Confirmed -> cancelled (admin)
                .and()
                .withExternal()
                .source(OrderStatus.DELIVERY_IN_PROGRESS).target(OrderStatus.COMPLETED).event(OrderEvent.RECEIVE) // Out for delivery -> completed
                .and()
                .withExternal()
                .source(OrderStatus.DELIVERY_IN_PROGRESS).target(OrderStatus.CANCELLED).event(OrderEvent.ADMIN_CANCEL)  // Out for delivery -> cancelled (admin)
                .and()
                .withExternal()
                .source(OrderStatus.COMPLETED).target(OrderStatus.CANCELLED).event(OrderEvent.ADMIN_CANCEL);  // Completed -> cancelled (admin)
    }

    @Override
    // State machine event listener
    public void configure(StateMachineConfigurationConfigurer<OrderStatus, OrderEvent> config) throws Exception {
        config.withConfiguration().listener(new StateMachineListenerAdapter<OrderStatus, OrderEvent>() {

            @Override
            public void eventNotAccepted(Message<OrderEvent> event) {
                // Triggered when the state machine rejects an event
                log.error("Rejected state: {}, triggering event: {}", event.getHeaders().get("order"), event.getPayload());
            }

            @Override
            public void stateChanged(State<OrderStatus, OrderEvent> from, State<OrderStatus, OrderEvent> to) {
                // Triggered when the state machine state changes
                log.info("state changed from " + (from == null ? "none" : from.getId()) + " to " + to.getId());
            }
        });
    }
}

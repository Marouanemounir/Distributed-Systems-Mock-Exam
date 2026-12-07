package ma.enset.orderservice.command.exceptions;

import ma.enset.coreapi.order.enums.OrderStatus;

public class IllegalOrderStatusTransitionException extends RuntimeException {
    public IllegalOrderStatusTransitionException(String orderId, OrderStatus from, OrderStatus to) {
        super(String.format("Order %s cannot move from %s to %s", orderId, from, to));
    }
}

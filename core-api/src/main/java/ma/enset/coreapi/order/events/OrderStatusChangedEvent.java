package ma.enset.coreapi.order.events;

import ma.enset.coreapi.order.enums.OrderStatus;

public record OrderStatusChangedEvent(String id, OrderStatus oldStatus, OrderStatus newStatus) {
}

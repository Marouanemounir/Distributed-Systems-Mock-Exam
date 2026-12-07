package ma.enset.coreapi.order.events;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import ma.enset.coreapi.order.enums.OrderStatus;
import ma.enset.coreapi.order.dtos.OrderLineDTO;

public record OrderCreatedEvent(String id, String customerId, Instant orderDate, LocalDate deliveryDate, String deliveryAddress, OrderStatus status, List<OrderLineDTO> lines) {
}

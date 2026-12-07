package ma.enset.orderservice.query.dtos;

import ma.enset.coreapi.order.enums.OrderStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record OrderResponseDTO(String id, String customerId, Instant orderDate, LocalDate deliveryDate,
                               String deliveryAddress, OrderStatus status, double total,
                               List<OrderLineResponseDTO> lines) {
}

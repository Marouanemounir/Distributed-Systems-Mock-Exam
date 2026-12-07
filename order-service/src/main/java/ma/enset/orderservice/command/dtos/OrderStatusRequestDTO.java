package ma.enset.orderservice.command.dtos;

import jakarta.validation.constraints.NotNull;
import ma.enset.coreapi.order.enums.OrderStatus;

public record OrderStatusRequestDTO(@NotNull OrderStatus status) {
}

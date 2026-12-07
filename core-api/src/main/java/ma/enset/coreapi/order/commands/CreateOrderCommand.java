package ma.enset.coreapi.order.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.time.LocalDate;
import java.util.List;
import ma.enset.coreapi.order.dtos.OrderLineDTO;

public record CreateOrderCommand(@TargetAggregateIdentifier String id, String customerId, LocalDate deliveryDate, String deliveryAddress, List<OrderLineDTO> lines) {
}

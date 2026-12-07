package ma.enset.coreapi.order.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import ma.enset.coreapi.order.enums.OrderStatus;

public record ChangeOrderStatusCommand(@TargetAggregateIdentifier String id, OrderStatus status) {
}

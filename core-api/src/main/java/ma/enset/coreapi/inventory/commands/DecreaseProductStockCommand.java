package ma.enset.coreapi.inventory.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record DecreaseProductStockCommand(@TargetAggregateIdentifier String id, int quantity, String orderId) {
}

package ma.enset.coreapi.inventory.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record AddProductStockCommand(@TargetAggregateIdentifier String id, int quantity) {
}

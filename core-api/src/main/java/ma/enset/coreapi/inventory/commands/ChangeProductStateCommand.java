package ma.enset.coreapi.inventory.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import ma.enset.coreapi.inventory.enums.ProductState;

public record ChangeProductStateCommand(@TargetAggregateIdentifier String id, ProductState state) {
}

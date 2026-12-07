package ma.enset.inventoryservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.coreapi.inventory.commands.CreateCategoryCommand;
import ma.enset.coreapi.inventory.commands.UpdateCategoryCommand;
import ma.enset.coreapi.inventory.events.CategoryCreatedEvent;
import ma.enset.coreapi.inventory.events.CategoryUpdatedEvent;
import ma.enset.inventoryservice.command.exceptions.InvalidCategoryException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor
public class CategoryAggregate {

    @AggregateIdentifier
    private String categoryId;
    private String name;
    private String description;

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand command) {
        if (command.name() == null || command.name().isBlank())
            throw new InvalidCategoryException("Category name is required");
        AggregateLifecycle.apply(new CategoryCreatedEvent(command.id(), command.name(), command.description()));
    }

    @CommandHandler
    public void handle(UpdateCategoryCommand command) {
        if (command.name() == null || command.name().isBlank())
            throw new InvalidCategoryException("Category name is required");
        AggregateLifecycle.apply(new CategoryUpdatedEvent(command.id(), command.name(), command.description()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        this.categoryId = event.id();
        this.name = event.name();
        this.description = event.description();
    }

    @EventSourcingHandler
    public void on(CategoryUpdatedEvent event) {
        this.name = event.name();
        this.description = event.description();
    }
}

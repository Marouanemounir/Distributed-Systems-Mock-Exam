package ma.enset.inventoryservice.command.aggregates;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.coreapi.inventory.commands.*;
import ma.enset.coreapi.inventory.enums.ProductState;
import ma.enset.coreapi.inventory.events.*;
import ma.enset.inventoryservice.command.exceptions.InsufficientStockException;
import ma.enset.inventoryservice.command.exceptions.InvalidProductException;
import ma.enset.inventoryservice.command.exceptions.ProductDiscontinuedException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor
@Slf4j
public class ProductAggregate {

    @AggregateIdentifier
    private String productId;
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;

    // ---------------------------------------------------------------- decision functions

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        validate(command.name(), command.price(), command.categoryId());
        if (command.quantity() < 0)
            throw new InvalidProductException("Quantity cannot be negative");
        ProductState initialState = command.quantity() > 0 ? ProductState.AVAILABLE : ProductState.OUT_OF_STOCK;
        AggregateLifecycle.apply(new ProductCreatedEvent(command.id(), command.name(), command.price(),
                command.quantity(), initialState, command.categoryId()));
    }

    @CommandHandler
    public void handle(UpdateProductCommand command) {
        validate(command.name(), command.price(), command.categoryId());
        AggregateLifecycle.apply(new ProductUpdatedEvent(command.id(), command.name(), command.price(), command.categoryId()));
    }

    @CommandHandler
    public void handle(AddProductStockCommand command) {
        if (command.quantity() <= 0)
            throw new InvalidProductException("Quantity to add must be positive");
        if (state == ProductState.DISCONTINUED)
            throw new ProductDiscontinuedException(productId);
        AggregateLifecycle.apply(new ProductStockIncreasedEvent(command.id(), command.quantity()));
        if (state == ProductState.OUT_OF_STOCK)
            AggregateLifecycle.apply(new ProductStateChangedEvent(command.id(), ProductState.AVAILABLE));
    }

    @CommandHandler
    public void handle(DecreaseProductStockCommand command) {
        if (state == ProductState.DISCONTINUED)
            throw new ProductDiscontinuedException(productId);
        if (command.quantity() <= 0)
            throw new InvalidProductException("Quantity to remove must be positive");
        if (command.quantity() > quantity)
            throw new InsufficientStockException(productId, command.quantity(), quantity);
        AggregateLifecycle.apply(new ProductStockDecreasedEvent(command.id(), command.quantity(), command.orderId()));
        if (quantity == 0)   // l'etat a deja ete mis a jour par l'EventSourcingHandler
            AggregateLifecycle.apply(new ProductStateChangedEvent(command.id(), ProductState.OUT_OF_STOCK));
    }

    @CommandHandler
    public void handle(ChangeProductStateCommand command) {
        if (command.state() == null)
            throw new InvalidProductException("State is required");
        if (command.state() == state) return;
        if (command.state() == ProductState.AVAILABLE && quantity == 0)
            throw new InvalidProductException("A product without stock cannot be AVAILABLE");
        AggregateLifecycle.apply(new ProductStateChangedEvent(command.id(), command.state()));
    }

    private void validate(String name, double price, String categoryId) {
        if (name == null || name.isBlank()) throw new InvalidProductException("Product name is required");
        if (price <= 0) throw new InvalidProductException("Price must be positive");
        if (categoryId == null || categoryId.isBlank()) throw new InvalidProductException("Category is required");
    }

    // ---------------------------------------------------------------- evolution functions

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.productId = event.id();
        this.name = event.name();
        this.price = event.price();
        this.quantity = event.quantity();
        this.state = event.state();
        this.categoryId = event.categoryId();
    }

    @EventSourcingHandler
    public void on(ProductUpdatedEvent event) {
        this.name = event.name();
        this.price = event.price();
        this.categoryId = event.categoryId();
    }

    @EventSourcingHandler
    public void on(ProductStockIncreasedEvent event) {
        this.quantity += event.quantity();
    }

    @EventSourcingHandler
    public void on(ProductStockDecreasedEvent event) {
        this.quantity -= event.quantity();
    }

    @EventSourcingHandler
    public void on(ProductStateChangedEvent event) {
        this.state = event.state();
    }
}

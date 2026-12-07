package ma.enset.inventoryservice.command;

import ma.enset.coreapi.inventory.commands.AddProductStockCommand;
import ma.enset.coreapi.inventory.commands.CreateProductCommand;
import ma.enset.coreapi.inventory.commands.DecreaseProductStockCommand;
import ma.enset.coreapi.inventory.enums.ProductState;
import ma.enset.coreapi.inventory.events.*;
import ma.enset.inventoryservice.command.aggregates.ProductAggregate;
import ma.enset.inventoryservice.command.exceptions.InsufficientStockException;
import ma.enset.inventoryservice.command.exceptions.InvalidProductException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductAggregateTest {

    private AggregateTestFixture<ProductAggregate> fixture;
    private final ProductCreatedEvent created =
            new ProductCreatedEvent("P1", "Laptop", 10000, 5, ProductState.AVAILABLE, "CAT-1");

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(ProductAggregate.class);
    }

    @Test
    void createProductWithoutStockIsOutOfStock() {
        fixture.givenNoPriorActivity()
                .when(new CreateProductCommand("P1", "Laptop", 10000, 0, "CAT-1"))
                .expectEvents(new ProductCreatedEvent("P1", "Laptop", 10000, 0, ProductState.OUT_OF_STOCK, "CAT-1"));
    }

    @Test
    void negativePriceIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateProductCommand("P1", "Laptop", -5, 3, "CAT-1"))
                .expectException(InvalidProductException.class);
    }

    @Test
    void decreaseStockToZeroSwitchesToOutOfStock() {
        fixture.given(created)
                .when(new DecreaseProductStockCommand("P1", 5, "O1"))
                .expectEvents(new ProductStockDecreasedEvent("P1", 5, "O1"),
                        new ProductStateChangedEvent("P1", ProductState.OUT_OF_STOCK));
    }

    @Test
    void decreaseMoreThanStockIsRejected() {
        fixture.given(created)
                .when(new DecreaseProductStockCommand("P1", 6, "O1"))
                .expectException(InsufficientStockException.class);
    }

    @Test
    void restockingMakesProductAvailableAgain() {
        fixture.given(created, new ProductStockDecreasedEvent("P1", 5, "O1"),
                        new ProductStateChangedEvent("P1", ProductState.OUT_OF_STOCK))
                .when(new AddProductStockCommand("P1", 10))
                .expectEvents(new ProductStockIncreasedEvent("P1", 10),
                        new ProductStateChangedEvent("P1", ProductState.AVAILABLE));
    }
}

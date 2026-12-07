package ma.enset.orderservice.command;

import ma.enset.coreapi.order.commands.ChangeOrderStatusCommand;
import ma.enset.coreapi.order.commands.CreateOrderCommand;
import ma.enset.coreapi.order.dtos.OrderLineDTO;
import ma.enset.coreapi.order.enums.OrderStatus;
import ma.enset.coreapi.order.events.OrderCreatedEvent;
import ma.enset.coreapi.order.events.OrderStatusChangedEvent;
import ma.enset.orderservice.command.aggregates.OrderAggregate;
import ma.enset.orderservice.command.exceptions.IllegalOrderStatusTransitionException;
import ma.enset.orderservice.command.exceptions.InvalidOrderException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

class OrderAggregateTest {

    private AggregateTestFixture<OrderAggregate> fixture;
    private final List<OrderLineDTO> lines = List.of(new OrderLineDTO("P1", "Laptop", 2, 10000, 10));
    private final OrderCreatedEvent created = new OrderCreatedEvent("O1", "C1", Instant.now(),
            LocalDate.now().plusDays(3), "Casablanca", OrderStatus.CREATED, lines);

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(OrderAggregate.class);
    }

    @Test
    void createOrderEmitsCreatedEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("O1", "C1", LocalDate.now().plusDays(3), "Casablanca", lines))
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(org.axonframework.test.matchers.Matchers.exactSequenceOf(
                        org.axonframework.test.matchers.Matchers.messageWithPayload(
                                org.hamcrest.Matchers.instanceOf(OrderCreatedEvent.class))));
    }

    @Test
    void orderWithoutLinesIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("O1", "C1", LocalDate.now().plusDays(3), "Casablanca", List.of()))
                .expectException(InvalidOrderException.class);
    }

    @Test
    void invalidDiscountIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("O1", "C1", null, "Casablanca",
                        List.of(new OrderLineDTO("P1", "Laptop", 1, 100, 150))))
                .expectException(InvalidOrderException.class);
    }

    @Test
    void createdOrderCanBeActivated() {
        fixture.given(created)
                .when(new ChangeOrderStatusCommand("O1", OrderStatus.ACTIVATED))
                .expectEvents(new OrderStatusChangedEvent("O1", OrderStatus.CREATED, OrderStatus.ACTIVATED));
    }

    @Test
    void createdOrderCannotBeDeliveredDirectly() {
        fixture.given(created)
                .when(new ChangeOrderStatusCommand("O1", OrderStatus.DELIVERED))
                .expectException(IllegalOrderStatusTransitionException.class);
    }

    @Test
    void shippedOrderCannotBeCancelled() {
        fixture.given(created,
                        new OrderStatusChangedEvent("O1", OrderStatus.CREATED, OrderStatus.ACTIVATED),
                        new OrderStatusChangedEvent("O1", OrderStatus.ACTIVATED, OrderStatus.IN_PREPARATION),
                        new OrderStatusChangedEvent("O1", OrderStatus.IN_PREPARATION, OrderStatus.SHIPPED))
                .when(new ChangeOrderStatusCommand("O1", OrderStatus.CANCELLED))
                .expectException(IllegalOrderStatusTransitionException.class);
    }
}

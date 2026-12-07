package ma.enset.orderservice.command.aggregates;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.coreapi.order.commands.ChangeOrderStatusCommand;
import ma.enset.coreapi.order.commands.CreateOrderCommand;
import ma.enset.coreapi.order.dtos.OrderLineDTO;
import ma.enset.coreapi.order.enums.OrderStatus;
import ma.enset.coreapi.order.events.OrderCreatedEvent;
import ma.enset.coreapi.order.events.OrderStatusChangedEvent;
import ma.enset.orderservice.command.exceptions.IllegalOrderStatusTransitionException;
import ma.enset.orderservice.command.exceptions.InvalidOrderException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static ma.enset.coreapi.order.enums.OrderStatus.*;

@Aggregate
@NoArgsConstructor
@Slf4j
public class OrderAggregate {

    /** Cycle de vie d'une commande : transitions autorisees depuis chaque statut. */
    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            CREATED, EnumSet.of(ACTIVATED, CANCELLED),
            ACTIVATED, EnumSet.of(IN_PREPARATION, CANCELLED),
            IN_PREPARATION, EnumSet.of(SHIPPED, CANCELLED),
            SHIPPED, EnumSet.of(DELIVERED),
            DELIVERED, EnumSet.noneOf(OrderStatus.class),
            CANCELLED, EnumSet.noneOf(OrderStatus.class));

    @AggregateIdentifier
    private String orderId;
    private String customerId;
    private OrderStatus status;
    private List<OrderLineDTO> lines = new ArrayList<>();

    // ---------------------------------------------------------------- decision functions

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        if (command.customerId() == null || command.customerId().isBlank())
            throw new InvalidOrderException("Customer is required");
        if (command.lines() == null || command.lines().isEmpty())
            throw new InvalidOrderException("An order must contain at least one line");
        if (command.deliveryDate() != null && command.deliveryDate().isBefore(LocalDate.now()))
            throw new InvalidOrderException("Delivery date cannot be in the past");
        for (OrderLineDTO line : command.lines()) {
            if (line.quantity() <= 0)
                throw new InvalidOrderException(String.format("Invalid quantity for product %s", line.productId()));
            if (line.discount() < 0 || line.discount() > 100)
                throw new InvalidOrderException(String.format("Discount must be between 0 and 100 (product %s)", line.productId()));
        }
        AggregateLifecycle.apply(new OrderCreatedEvent(command.id(), command.customerId(), Instant.now(),
                command.deliveryDate(), command.deliveryAddress(), CREATED, command.lines()));
    }

    @CommandHandler
    public void handle(ChangeOrderStatusCommand command) {
        if (command.status() == null) throw new InvalidOrderException("Status is required");
        if (!TRANSITIONS.get(status).contains(command.status()))
            throw new IllegalOrderStatusTransitionException(orderId, status, command.status());
        AggregateLifecycle.apply(new OrderStatusChangedEvent(orderId, status, command.status()));
    }

    // ---------------------------------------------------------------- evolution functions

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.orderId = event.id();
        this.customerId = event.customerId();
        this.status = event.status();
        this.lines = new ArrayList<>(event.lines());
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent event) {
        this.status = event.newStatus();
    }
}

package ma.enset.orderservice.query.handlers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.coreapi.order.events.OrderCreatedEvent;
import ma.enset.coreapi.order.events.OrderStatusChangedEvent;
import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.entities.OrderLine;
import ma.enset.orderservice.query.repositories.OrderRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ProcessingGroup("orders-projection")
@AllArgsConstructor
@Slf4j
@Transactional
public class OrderEventHandler {

    private final OrderRepository orderRepository;

    @EventHandler
    public void on(OrderCreatedEvent event) {
        log.info("Projecting OrderCreatedEvent {}", event.id());
        Order order = Order.builder()
                .id(event.id()).customerId(event.customerId()).orderDate(event.orderDate())
                .deliveryDate(event.deliveryDate()).deliveryAddress(event.deliveryAddress())
                .status(event.status())
                .build();
        event.lines().forEach(l -> order.getLines().add(OrderLine.builder()
                .productId(l.productId()).productName(l.productName()).quantity(l.quantity())
                .unitPrice(l.unitPrice()).discount(l.discount()).order(order)
                .build()));
        orderRepository.save(order);
    }

    @EventHandler
    public void on(OrderStatusChangedEvent event) {
        orderRepository.findById(event.id()).ifPresent(o -> o.setStatus(event.newStatus()));
    }

    @ResetHandler
    public void reset() {
        orderRepository.deleteAll();
    }
}

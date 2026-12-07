package ma.enset.orderservice.kafka;

import lombok.extern.slf4j.Slf4j;
import ma.enset.coreapi.order.dtos.OrderLineDTO;
import ma.enset.coreapi.order.events.OrderCreatedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Pont Axon -> Kafka : un processeur d'evenements dedie (groupe distinct de la projection),
 * pour que la publication Kafka et la base de lecture avancent independamment.
 */
@Component
@ProcessingGroup("orders-kafka-publisher")
@Slf4j
public class OrderKafkaPublisher {

    private final KafkaTemplate<String, OrderKafkaEvent> kafkaTemplate;
    private final String topic;

    public OrderKafkaPublisher(KafkaTemplate<String, OrderKafkaEvent> kafkaTemplate,
                               @Value("${app.kafka.orders-topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        double total = event.lines().stream()
                .mapToDouble(l -> l.quantity() * l.unitPrice() * (1 - l.discount() / 100))
                .sum();
        int items = event.lines().stream().mapToInt(OrderLineDTO::quantity).sum();
        OrderKafkaEvent message = new OrderKafkaEvent(event.id(), event.customerId(), event.status().name(),
                items, total, event.orderDate().toEpochMilli());
        kafkaTemplate.send(topic, event.id(), message);
        log.info("Order {} published to Kafka topic {} (total={})", event.id(), topic, total);
    }
}

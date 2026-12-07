package ma.enset.orderservice.kafka;

/** Message publie sur le topic Kafka des commandes (consomme par analytics-service). */
public record OrderKafkaEvent(String orderId, String customerId, String status,
                              int itemsCount, double total, long timestamp) {
}

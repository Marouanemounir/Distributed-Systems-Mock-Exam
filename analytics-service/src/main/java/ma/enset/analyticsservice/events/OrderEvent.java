package ma.enset.analyticsservice.events;

/** Message lu sur le topic orders-topic (publie par order-service). */
public record OrderEvent(String orderId, String customerId, String status,
                         int itemsCount, double total, long timestamp) {
}

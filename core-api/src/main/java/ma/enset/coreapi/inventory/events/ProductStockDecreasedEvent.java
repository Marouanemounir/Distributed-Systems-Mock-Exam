package ma.enset.coreapi.inventory.events;

public record ProductStockDecreasedEvent(String id, int quantity, String orderId) {
}

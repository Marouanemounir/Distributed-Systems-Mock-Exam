package ma.enset.coreapi.inventory.events;

public record ProductStockIncreasedEvent(String id, int quantity) {
}

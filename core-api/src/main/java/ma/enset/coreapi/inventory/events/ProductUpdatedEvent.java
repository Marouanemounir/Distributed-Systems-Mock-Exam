package ma.enset.coreapi.inventory.events;

public record ProductUpdatedEvent(String id, String name, double price, String categoryId) {
}

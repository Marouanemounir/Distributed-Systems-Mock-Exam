package ma.enset.coreapi.inventory.events;

import ma.enset.coreapi.inventory.enums.ProductState;

public record ProductCreatedEvent(String id, String name, double price, int quantity, ProductState state, String categoryId) {
}

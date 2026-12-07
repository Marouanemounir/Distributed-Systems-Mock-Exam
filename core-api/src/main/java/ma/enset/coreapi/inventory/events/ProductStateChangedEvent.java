package ma.enset.coreapi.inventory.events;

import ma.enset.coreapi.inventory.enums.ProductState;

public record ProductStateChangedEvent(String id, ProductState state) {
}

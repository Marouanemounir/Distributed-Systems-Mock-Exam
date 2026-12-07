package ma.enset.inventoryservice.query.handlers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.coreapi.inventory.events.*;
import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.repositories.CategoryRepository;
import ma.enset.inventoryservice.query.repositories.ProductRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ProcessingGroup("inventory-projection")
@AllArgsConstructor
@Slf4j
@Transactional
public class InventoryEventHandler {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        categoryRepository.save(Category.builder()
                .id(event.id()).name(event.name()).description(event.description()).build());
    }

    @EventHandler
    public void on(CategoryUpdatedEvent event) {
        categoryRepository.findById(event.id()).ifPresent(c -> {
            c.setName(event.name());
            c.setDescription(event.description());
        });
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        log.info("Projecting ProductCreatedEvent {}", event.id());
        productRepository.save(Product.builder()
                .id(event.id()).name(event.name()).price(event.price()).quantity(event.quantity())
                .state(event.state())
                .category(categoryRepository.findById(event.categoryId()).orElse(null))
                .build());
    }

    @EventHandler
    public void on(ProductUpdatedEvent event) {
        productRepository.findById(event.id()).ifPresent(p -> {
            p.setName(event.name());
            p.setPrice(event.price());
            p.setCategory(categoryRepository.findById(event.categoryId()).orElse(null));
        });
    }

    @EventHandler
    public void on(ProductStockIncreasedEvent event) {
        productRepository.findById(event.id()).ifPresent(p -> p.setQuantity(p.getQuantity() + event.quantity()));
    }

    @EventHandler
    public void on(ProductStockDecreasedEvent event) {
        log.info("Stock of {} decreased by {} (order {})", event.id(), event.quantity(), event.orderId());
        productRepository.findById(event.id()).ifPresent(p -> p.setQuantity(p.getQuantity() - event.quantity()));
    }

    @EventHandler
    public void on(ProductStateChangedEvent event) {
        productRepository.findById(event.id()).ifPresent(p -> p.setState(event.state()));
    }

    @ResetHandler
    public void reset() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }
}

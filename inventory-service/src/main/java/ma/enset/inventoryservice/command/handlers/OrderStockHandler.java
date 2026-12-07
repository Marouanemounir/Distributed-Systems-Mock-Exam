package ma.enset.inventoryservice.command.handlers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.coreapi.inventory.commands.DecreaseProductStockCommand;
import ma.enset.coreapi.order.events.OrderCreatedEvent;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * Choregraphie : quand order-service publie une commande creee, l'inventaire reserve le stock
 * de chaque ligne. Aucun appel synchrone entre les deux services.
 */
@Component
@ProcessingGroup("order-stock")
@AllArgsConstructor
@Slf4j
public class OrderStockHandler {

    private final CommandGateway commandGateway;

    @EventHandler
    public void on(OrderCreatedEvent event) {
        event.lines().forEach(line ->
                commandGateway.send(new DecreaseProductStockCommand(line.productId(), line.quantity(), event.id()))
                        .whenComplete((r, ex) -> {
                            if (ex != null)
                                log.warn("Stock not decreased for product {} (order {}): {}",
                                        line.productId(), event.id(), ex.getMessage());
                        }));
    }
}

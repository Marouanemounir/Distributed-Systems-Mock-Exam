package ma.enset.inventoryservice.command.seed;

import lombok.extern.slf4j.Slf4j;
import ma.enset.coreapi.inventory.commands.CreateCategoryCommand;
import ma.enset.coreapi.inventory.commands.CreateProductCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

/** Donnees de demonstration ; identifiants fixes pour rester idempotent au redemarrage. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class InventoryDataInitializer implements CommandLineRunner {

    private final CommandGateway commandGateway;

    public InventoryDataInitializer(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @Override
    public void run(String... args) {
        List<Object> commands = List.of(
                new CreateCategoryCommand("CAT-1", "Ordinateurs", "PC portables et de bureau"),
                new CreateCategoryCommand("CAT-2", "Smartphones", "Telephones mobiles"),
                new CreateCategoryCommand("CAT-3", "Accessoires", "Peripheriques et accessoires"),
                new CreateProductCommand("P-001", "Dell XPS 13", 14500, 25, "CAT-1"),
                new CreateProductCommand("P-002", "MacBook Air M3", 13900, 15, "CAT-1"),
                new CreateProductCommand("P-003", "iPhone 16", 11000, 40, "CAT-2"),
                new CreateProductCommand("P-004", "Samsung Galaxy S25", 9800, 30, "CAT-2"),
                new CreateProductCommand("P-005", "Souris Logitech MX Master", 950, 100, "CAT-3"),
                new CreateProductCommand("P-006", "Clavier mecanique", 700, 0, "CAT-3"));
        commands.forEach(command -> {
            try {
                commandGateway.sendAndWait(command);
                log.info("Seed {} created", command);
            } catch (Exception e) {
                log.info("Seed already present: {}", command.getClass().getSimpleName());
            }
        });
    }
}

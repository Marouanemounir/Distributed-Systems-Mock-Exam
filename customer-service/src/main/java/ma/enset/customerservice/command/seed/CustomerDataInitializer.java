package ma.enset.customerservice.command.seed;

import lombok.extern.slf4j.Slf4j;
import ma.enset.coreapi.customer.commands.CreateCustomerCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Jeu de donnees de demonstration. Les identifiants sont fixes : au redemarrage, la creation
 * d'un agregat deja present dans l'Event Store est refusee, ce qui rend l'initialisation idempotente.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class CustomerDataInitializer implements CommandLineRunner {

    private final CommandGateway commandGateway;

    public CustomerDataInitializer(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @Override
    public void run(String... args) {
        List.of(
                new CreateCustomerCommand("C-001", "Hassan El Amrani", "12 Bd Zerktouni, Casablanca", "hassan@gmail.com", "0612345678"),
                new CreateCustomerCommand("C-002", "Imane Bennani", "5 Rue Hassan II, Mohammedia", "imane@gmail.com", "0623456789"),
                new CreateCustomerCommand("C-003", "Yassine Alaoui", "Av. Mohammed V, Rabat", "yassine@gmail.com", "0634567890")
        ).forEach(command -> {
            try {
                commandGateway.sendAndWait(command);
                log.info("Seed customer {} created", command.id());
            } catch (Exception e) {
                log.info("Seed customer {} already exists", command.id());
            }
        });
    }
}

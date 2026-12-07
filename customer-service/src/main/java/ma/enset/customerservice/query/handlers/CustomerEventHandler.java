package ma.enset.customerservice.query.handlers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.coreapi.customer.events.CustomerCreatedEvent;
import ma.enset.coreapi.customer.events.CustomerDeletedEvent;
import ma.enset.coreapi.customer.events.CustomerUpdatedEvent;
import ma.enset.customerservice.query.entities.Customer;
import ma.enset.customerservice.query.repositories.CustomerRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;

/** Projection : maintient la base de lecture a partir des evenements de l'Event Store. */
@Component
@ProcessingGroup("customers-projection")
@AllArgsConstructor
@Slf4j
public class CustomerEventHandler {

    private final CustomerRepository customerRepository;

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        log.info("Projecting CustomerCreatedEvent {}", event.id());
        customerRepository.save(Customer.builder()
                .id(event.id()).name(event.name()).address(event.address())
                .email(event.email()).phone(event.phone())
                .build());
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        customerRepository.findById(event.id()).ifPresent(customer -> {
            customer.setName(event.name());
            customer.setAddress(event.address());
            customer.setEmail(event.email());
            customer.setPhone(event.phone());
            customerRepository.save(customer);
        });
    }

    @EventHandler
    public void on(CustomerDeletedEvent event) {
        customerRepository.deleteById(event.id());
    }

    /** Appele avant un rejeu complet des evenements (reconstruction de la base de lecture). */
    @ResetHandler
    public void reset() {
        customerRepository.deleteAll();
    }
}

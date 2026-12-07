package ma.enset.customerservice.command.aggregates;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.coreapi.customer.commands.CreateCustomerCommand;
import ma.enset.coreapi.customer.commands.DeleteCustomerCommand;
import ma.enset.coreapi.customer.commands.UpdateCustomerCommand;
import ma.enset.coreapi.customer.events.CustomerCreatedEvent;
import ma.enset.coreapi.customer.events.CustomerDeletedEvent;
import ma.enset.coreapi.customer.events.CustomerUpdatedEvent;
import ma.enset.customerservice.command.exceptions.CustomerDeletedException;
import ma.enset.customerservice.command.exceptions.InvalidCustomerException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.regex.Pattern;

@Aggregate
@NoArgsConstructor
@Slf4j
public class CustomerAggregate {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    @AggregateIdentifier
    private String customerId;
    private String name;
    private String address;
    private String email;
    private String phone;
    private boolean deleted;

    // ---------------------------------------------------------------- decision functions

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {
        log.info("CreateCustomerCommand received for {}", command.id());
        validate(command.name(), command.email());
        AggregateLifecycle.apply(new CustomerCreatedEvent(
                command.id(), command.name(), command.address(), command.email(), command.phone()));
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand command) {
        if (deleted) throw new CustomerDeletedException(customerId);
        validate(command.name(), command.email());
        AggregateLifecycle.apply(new CustomerUpdatedEvent(
                command.id(), command.name(), command.address(), command.email(), command.phone()));
    }

    @CommandHandler
    public void handle(DeleteCustomerCommand command) {
        if (deleted) throw new CustomerDeletedException(customerId);
        AggregateLifecycle.apply(new CustomerDeletedEvent(command.id()));
    }

    private void validate(String name, String email) {
        if (name == null || name.isBlank())
            throw new InvalidCustomerException("Customer name is required");
        if (email == null || !EMAIL.matcher(email).matches())
            throw new InvalidCustomerException(String.format("Invalid email address: %s", email));
    }

    // ---------------------------------------------------------------- evolution functions

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        this.customerId = event.id();
        this.name = event.name();
        this.address = event.address();
        this.email = event.email();
        this.phone = event.phone();
        this.deleted = false;
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        this.name = event.name();
        this.address = event.address();
        this.email = event.email();
        this.phone = event.phone();
    }

    @EventSourcingHandler
    public void on(CustomerDeletedEvent event) {
        this.deleted = true;
    }
}

package ma.enset.customerservice.command;

import ma.enset.coreapi.customer.commands.CreateCustomerCommand;
import ma.enset.coreapi.customer.commands.DeleteCustomerCommand;
import ma.enset.coreapi.customer.commands.UpdateCustomerCommand;
import ma.enset.coreapi.customer.events.CustomerCreatedEvent;
import ma.enset.coreapi.customer.events.CustomerDeletedEvent;
import ma.enset.coreapi.customer.events.CustomerUpdatedEvent;
import ma.enset.customerservice.command.aggregates.CustomerAggregate;
import ma.enset.customerservice.command.exceptions.CustomerDeletedException;
import ma.enset.customerservice.command.exceptions.InvalidCustomerException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerAggregateTest {

    private AggregateTestFixture<CustomerAggregate> fixture;
    private final CustomerCreatedEvent created =
            new CustomerCreatedEvent("C1", "Hassan", "Casablanca", "hassan@gmail.com", "0600000001");

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(CustomerAggregate.class);
    }

    @Test
    void createCustomerEmitsCreatedEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand("C1", "Hassan", "Casablanca", "hassan@gmail.com", "0600000001"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(created);
    }

    @Test
    void createCustomerWithInvalidEmailIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand("C1", "Hassan", "Casablanca", "not-an-email", "0600000001"))
                .expectException(InvalidCustomerException.class);
    }

    @Test
    void updateCustomerEmitsUpdatedEvent() {
        fixture.given(created)
                .when(new UpdateCustomerCommand("C1", "Hassan", "Rabat", "hassan@gmail.com", "0600000001"))
                .expectEvents(new CustomerUpdatedEvent("C1", "Hassan", "Rabat", "hassan@gmail.com", "0600000001"));
    }

    @Test
    void deletedCustomerCannotBeUpdated() {
        fixture.given(created, new CustomerDeletedEvent("C1"))
                .when(new UpdateCustomerCommand("C1", "Hassan", "Rabat", "hassan@gmail.com", "0600000001"))
                .expectException(CustomerDeletedException.class);
    }

    @Test
    void deleteCustomerEmitsDeletedEvent() {
        fixture.given(created)
                .when(new DeleteCustomerCommand("C1"))
                .expectEvents(new CustomerDeletedEvent("C1"));
    }
}

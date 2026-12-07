package ma.enset.customerservice.command.exceptions;

public class CustomerDeletedException extends RuntimeException {
    public CustomerDeletedException(String customerId) {
        super(String.format("Customer %s has been deleted", customerId));
    }
}

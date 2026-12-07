package ma.enset.inventoryservice.command.exceptions;

public class ProductDiscontinuedException extends RuntimeException {
    public ProductDiscontinuedException(String productId) {
        super(String.format("Product %s is discontinued", productId));
    }
}

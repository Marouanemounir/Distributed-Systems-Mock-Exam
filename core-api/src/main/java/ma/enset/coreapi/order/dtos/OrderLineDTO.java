package ma.enset.coreapi.order.dtos;

public record OrderLineDTO(String productId, String productName, int quantity, double unitPrice, double discount) {
}

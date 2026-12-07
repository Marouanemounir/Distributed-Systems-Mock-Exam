package ma.enset.orderservice.query.dtos;

public record OrderLineResponseDTO(Long id, String productId, String productName, int quantity,
                                   double unitPrice, double discount, double amount) {
}

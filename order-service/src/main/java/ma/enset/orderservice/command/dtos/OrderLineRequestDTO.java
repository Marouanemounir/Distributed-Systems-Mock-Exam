package ma.enset.orderservice.command.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/** Le prix unitaire n'est pas fourni par le client : il est lu dans le catalogue. */
public record OrderLineRequestDTO(
        @NotBlank String productId,
        @Positive int quantity,
        @Min(0) @Max(100) double discount) {
}

package ma.enset.inventoryservice.command.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record ProductRequestDTO(
        @NotBlank String name,
        @Positive double price,
        @Min(0) int quantity,
        @NotBlank String categoryId) {
}

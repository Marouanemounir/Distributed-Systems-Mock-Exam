package ma.enset.inventoryservice.command.dtos;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequestDTO(@NotBlank String name, String description) {
}

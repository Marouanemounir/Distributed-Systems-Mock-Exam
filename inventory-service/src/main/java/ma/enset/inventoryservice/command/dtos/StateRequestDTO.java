package ma.enset.inventoryservice.command.dtos;

import jakarta.validation.constraints.NotNull;
import ma.enset.coreapi.inventory.enums.ProductState;

public record StateRequestDTO(@NotNull ProductState state) {
}

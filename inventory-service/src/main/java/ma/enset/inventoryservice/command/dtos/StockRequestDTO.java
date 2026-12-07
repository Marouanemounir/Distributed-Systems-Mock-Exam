package ma.enset.inventoryservice.command.dtos;

import jakarta.validation.constraints.Positive;

public record StockRequestDTO(@Positive int quantity) {
}

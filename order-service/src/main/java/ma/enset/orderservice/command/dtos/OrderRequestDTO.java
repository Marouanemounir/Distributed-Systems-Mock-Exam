package ma.enset.orderservice.command.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDate;
import java.util.List;

public record OrderRequestDTO(
        @NotBlank String customerId,
        LocalDate deliveryDate,
        @NotBlank String deliveryAddress,
        @NotEmpty List<@Valid OrderLineRequestDTO> lines) {
}

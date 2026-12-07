package ma.enset.customerservice.command.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequestDTO(
        @NotBlank String name,
        String address,
        @NotBlank @Email String email,
        String phone) {
}

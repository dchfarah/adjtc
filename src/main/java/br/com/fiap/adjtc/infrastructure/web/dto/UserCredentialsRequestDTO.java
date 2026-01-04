package br.com.fiap.adjtc.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UserCredentialsRequestDTO(

        @Schema(description = "Login for validation")
        @NotNull(message = "The login is required")
        String login,

        @Schema(description = "Password of the user")
        @NotNull(message = "The password is required")
        String password
) {
}

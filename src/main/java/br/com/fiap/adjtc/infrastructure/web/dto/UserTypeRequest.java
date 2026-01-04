package br.com.fiap.adjtc.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UserTypeRequest(
        @Schema(description = "Name of the user type")
        @NotNull(message = "The name is required")
        String name
) {
}

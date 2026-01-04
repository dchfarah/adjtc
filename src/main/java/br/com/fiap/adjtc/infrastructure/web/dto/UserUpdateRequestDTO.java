package br.com.fiap.adjtc.infrastructure.web.dto;

import br.com.fiap.adjtc.domain.model.UserRole;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UserUpdateRequestDTO(

        @Schema(description = "An update for the user's name")
        @NotNull(message = "The name is required")
        String name,

        @Schema(description = "Changes to the user's address")
        @NotNull(message = "The address is required")
        String address,

        @Schema(description = "Change the role of the user on the system")
        @NotNull(message = "The user's role must be informed")
        @JsonProperty("user_role")
        UserRole userRole
) {
}

package br.com.fiap.adjtc.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UserUpdateRequest(

        @Schema(description = "An update for the user's name")
        @NotNull(message = "The name is required")
        String name,

        @Schema(description = "Changes to the user's address")
        @NotNull(message = "The address is required")
        String address,

        @Schema(description = "Change the type of the user on the system")
        @NotNull(message = "The user's type must be informed")
        @JsonProperty("user_type")
        String userType
) {
}

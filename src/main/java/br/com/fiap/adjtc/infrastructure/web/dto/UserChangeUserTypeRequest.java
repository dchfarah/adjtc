package br.com.fiap.adjtc.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UserChangeUserTypeRequest(
        @Schema(description = "Login of the user")
        @NotNull(message = "The login is required")
        String login,

        @Schema(description = "User type name of the user")
        @NotNull(message = "The user type name is required")
        @JsonProperty("user_type_name")
        String userTypeName
) {
}

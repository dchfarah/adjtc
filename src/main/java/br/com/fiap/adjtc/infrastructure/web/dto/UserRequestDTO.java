package br.com.fiap.adjtc.infrastructure.web.dto;

import br.com.fiap.adjtc.domain.model.UserRole;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record UserRequestDTO(

        @Schema(description = "Name of the user")
        @NotNull(message = "The name is required")
        String name,

        @Schema(description = "Email address")
        @NotNull(message = "The email is required")
        @Email(message = "The email must be in a valid format")
        String email,

        @Schema(description = "A login for the user")
        @NotNull(message = "The login is required")
        String login,

        @Schema(description = "Password for the user")
        @NotNull(message = "The password is required")
        String password,

        @Schema(description = "User's address")
        @NotNull(message = "The address is required")
        String address,

        @Schema(description = "The role that the user will be on the system")
        @NotNull(message = "The user's role must be informed")
        @JsonProperty("user_role")
        UserRole userRole
) {
}

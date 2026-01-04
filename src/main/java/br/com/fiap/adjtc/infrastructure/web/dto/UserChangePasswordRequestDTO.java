package br.com.fiap.adjtc.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UserChangePasswordRequestDTO(
        @Schema(description = "User login for change password")
        @NotNull(message = "The login is required")
        String login,

        @Schema(description = "The current password to be changed")
        @NotNull(message = "The current password must be informed for validation")
        @JsonProperty("current_password")
        String currentPassword,

        @Schema(description = "New password for user")
        @NotNull(message = "A new password must be informed")
        @JsonProperty("new_password")
        String newPassword
) {
}

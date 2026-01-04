package br.com.fiap.adjtc.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record RestaurantRequest(
        @Schema(description = "Name of the restaurant")
        @NotNull(message = "The name is required")
        String name,

        @Schema(description = "Address of the restaurant")
        @NotNull(message = "The address is required")
        String address,

        @Schema(description = "Cuisine type of the restaurant")
        @NotNull(message = "The cuisine type is required")
        @JsonProperty("cuisine_type")
        String cuisineType,

        @Schema(description = "Opening hours of the restaurant")
        @NotNull(message = "The opening hours is required")
        @JsonProperty("opening_hours")
        String openingHours,

        @Schema(description = "Owner id of the restaurant")
        @NotNull(message = "The owner user id is required")
        @JsonProperty("owner_id")
        Long ownerId
) {
}

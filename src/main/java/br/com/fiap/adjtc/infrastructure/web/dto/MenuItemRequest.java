package br.com.fiap.adjtc.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MenuItemRequest(
        @Schema(description = "Name of the menu item")
        @NotNull(message = "The name is required")
        String name,

        @Schema(description = "Description of the menu item")
        @NotNull(message = "The description is required")
        String description,

        @Schema(description = "Price of the menu item")
        @NotNull(message = "The price is required")
        BigDecimal price,

        @Schema(description = "Indicates if the item is available for purchase only within the restaurant")
        @NotNull(message = "The flag is required")
        @JsonProperty("available_in_restaurant_only")
        boolean availableInRestaurantOnly,

        @Schema(description = "Photo's path of the menu item")
        @NotNull(message = "The photo's path is required")
        String photo
) {
}

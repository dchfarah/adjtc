package br.com.fiap.adjtc.infrastructure.web.controller;

import br.com.fiap.adjtc.application.usecase.*;
import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.infrastructure.web.dto.RestaurantRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/restaurants")
public class RestaurantController {
    private final CreateRestaurantUseCase createRestaurantUseCase;
    private final DeleteRestaurantByIdUseCase deleteRestaurantByIdUseCase;
    private final GetRestaurantByIdUseCase getRestaurantByIdUseCase;
    private final GetRestaurantsUseCase getRestaurantsUseCase;
    private final UpdateRestaurantUseCase updateRestaurantUseCase;

    public RestaurantController(
            CreateRestaurantUseCase createRestaurantUseCase,
            DeleteRestaurantByIdUseCase deleteRestaurantByIdUseCase,
            GetRestaurantByIdUseCase getRestaurantByIdUseCase,
            GetRestaurantsUseCase getRestaurantsUseCase,
            UpdateRestaurantUseCase updateRestaurantUseCase
    ) {
        this.createRestaurantUseCase = createRestaurantUseCase;
        this.deleteRestaurantByIdUseCase = deleteRestaurantByIdUseCase;
        this.getRestaurantByIdUseCase = getRestaurantByIdUseCase;
        this.getRestaurantsUseCase = getRestaurantsUseCase;
        this.updateRestaurantUseCase = updateRestaurantUseCase;
    }

    @PostMapping
    @Tag(name = "Restaurant", description = "Save a new restaurant")
    @Operation(
            summary = "Registers a new restaurant",
            description = "Creates a new restaurant using provided information."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Restaurant created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "500", description = "Error saving entity")
    })
    public ResponseEntity<Void> create(@Valid @RequestBody RestaurantRequest request) {
        createRestaurantUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED.value()).build();
    }

    @DeleteMapping("/{id}")
    @Tag(name = "Restaurant", description = "Delete a restaurant type by ID")
    @Operation(
            summary = "Delete a restaurant",
            description = "Removes the restaurant identified by the specified ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Restaurant deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        deleteRestaurantByIdUseCase.execute(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
    }

    @GetMapping("/{id}")
    @Tag(name = "Restaurant", description = "Retrieve restaurant by ID")
    @Operation(
            summary = "Restaurant search by ID",
            description = "Search restaurant by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Find restaurant by provided ID."
            )
    })
    public ResponseEntity<Restaurant> findById(@PathVariable Long id){
        return ResponseEntity.ok(getRestaurantByIdUseCase.execute(id));
    }

    @GetMapping
    @Tag(name = "Restaurant", description = "Retrieve all restaurants")
    @Operation(
            summary = "Retrieve restaurants with pagination",
            description = "Searches all restaurants with pagination parameters."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ok")
    })
    public ResponseEntity<Page<Restaurant>> findAll(
            @RequestParam(name = "page", required = true, defaultValue = "0") int page,
            @RequestParam(name = "size", required = true, defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(getRestaurantsUseCase.execute(pageable));
    }

    @PutMapping("/{id}")
    @Tag(name = "Restaurant", description = "Update restaurant fields")
    @Operation(
            summary = "Update restaurant fields NAME, ADDRESS, CUISINE_TYPE, OPENING_HOURS and OWNER",
            description = "Updates specified field of the restaurant identified by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Restaurant fields updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<Void> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody RestaurantRequest restaurantRequest
    ) {
        updateRestaurantUseCase.execute(id, restaurantRequest);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
    }
}

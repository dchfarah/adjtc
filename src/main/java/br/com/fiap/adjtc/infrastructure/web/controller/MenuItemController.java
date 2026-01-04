package br.com.fiap.adjtc.infrastructure.web.controller;

import br.com.fiap.adjtc.application.usecase.*;
import br.com.fiap.adjtc.domain.model.MenuItem;
import br.com.fiap.adjtc.infrastructure.web.dto.MenuItemRequest;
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
@RequestMapping("/api/v1/menu-items")
@Tag(name = "MenuItem", description = "Menu item CRUD operations")
public class MenuItemController {
    private final CreateMenuItemUseCase createMenuItemUseCase;
    private final DeleteMenuItemByIdUseCase deleteMenuItemByIdUseCase;
    private final GetMenuItemByIdUseCase getMenuItemByIdUseCase;
    private final GetMenuItemsUseCase getMenuItemsUseCase;
    private final UpdateMenuItemUseCase updateMenuItemUseCase;

    public MenuItemController(
            CreateMenuItemUseCase createMenuItemUseCase,
            DeleteMenuItemByIdUseCase deleteMenuItemByIdUseCase,
            GetMenuItemByIdUseCase getMenuItemByIdUseCase,
            GetMenuItemsUseCase getMenuItemsUseCase,
            UpdateMenuItemUseCase updateMenuItemUseCase
    ) {
        this.createMenuItemUseCase = createMenuItemUseCase;
        this.deleteMenuItemByIdUseCase = deleteMenuItemByIdUseCase;
        this.getMenuItemByIdUseCase = getMenuItemByIdUseCase;
        this.getMenuItemsUseCase = getMenuItemsUseCase;
        this.updateMenuItemUseCase = updateMenuItemUseCase;
    }

    @PostMapping
    @Tag(name = "MenuItem", description = "Save a new menu item")
    @Operation(
            summary = "Registers a new menu item",
            description = "Creates a new menu item using provided information."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Menu item created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "500", description = "Error saving entity")
    })
    public ResponseEntity<Void> create(@Valid @RequestBody MenuItemRequest request) {
        var newMenuItem =
                MenuItem.builder()
                        .name(request.name())
                        .description(request.description())
                        .price(request.price())
                        .availableInRestaurantOnly(request.availableInRestaurantOnly())
                        .photo(request.photo())
                        .build();
        createMenuItemUseCase.execute(newMenuItem);
        return ResponseEntity.status(HttpStatus.CREATED.value()).build();
    }

    @DeleteMapping("/{id}")
    @Tag(name = "MenuItem", description = "Delete a menu item by ID")
    @Operation(
            summary = "Delete a menu item",
            description = "Removes the menu item identified by the specified ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Menu item deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Menu item not found")
    })
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        deleteMenuItemByIdUseCase.execute(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
    }

    @GetMapping("/{id}")
    @Tag(name = "MenuItem", description = "Retrieve menu item by ID")
    @Operation(
            summary = "Menu item search by ID",
            description = "Search menu item by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Find menu item by provided ID."
            )
    })
    public ResponseEntity<MenuItem> findById(@PathVariable Long id){
        return ResponseEntity.ok(getMenuItemByIdUseCase.execute(id));
    }

    @GetMapping
    @Tag(name = "MenuItem", description = "Retrieve all menu items")
    @Operation(
            summary = "Retrieve menu items with pagination",
            description = "Searches all menu items with pagination parameters."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ok")
    })
    public ResponseEntity<Page<MenuItem>> findAll(
            @RequestParam(name = "page", required = true, defaultValue = "0") int page,
            @RequestParam(name = "size", required = true, defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(getMenuItemsUseCase.execute(pageable));
    }

    @PutMapping("/{id}")
    @Tag(name = "MenuItem", description = "Update menu item fields")
    @Operation(
            summary = "Update menu item fields including NAME, " +
                    "DESCRIPTION, AVAILABLE_IN_RESTAURANT_ONLY, PRICE and PHOTO",
            description = "Updates specified fields of the menu item identified by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Menu item fields updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Menu Item not found")
    })
    public ResponseEntity<Void> updateMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody MenuItemRequest menuItemRequest
    ) {
        updateMenuItemUseCase.execute(id, menuItemRequest);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
    }
}

package br.com.fiap.adjtc.infrastructure.web.controller;

import br.com.fiap.adjtc.application.usecase.*;
import br.com.fiap.adjtc.domain.model.MenuItem;
import br.com.fiap.adjtc.infrastructure.web.dto.MenuItemRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MenuItemController.class)
@DisplayName("MenuItemController")
class MenuItemControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateMenuItemUseCase createMenuItemUseCase;

    @MockitoBean
    private DeleteMenuItemByIdUseCase deleteMenuItemByIdUseCase;

    @MockitoBean
    private GetMenuItemByIdUseCase getMenuItemByIdUseCase;

    @MockitoBean
    private GetMenuItemsUseCase getMenuItemsUseCase;

    @MockitoBean
    private UpdateMenuItemUseCase updateMenuItemUseCase;

    private String asJsonString(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Test
    @DisplayName("Should return CREATED when creating valid menu item")
    void shouldReturnCreatedWhenCreatingValidMenuItem() throws Exception {
        MenuItemRequest request = new MenuItemRequest(
                "Truffle Pasta",
                "Delicious pasta with fresh truffles",
                new BigDecimal("25.50"),
                true,
                "/app/shared_files/photos/dishes/8987132.jpg"
        );

        when(createMenuItemUseCase.execute(any(MenuItem.class))).thenReturn(any(MenuItem.class));

        mockMvc.perform(post("/api/v1/menu-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should return NO_CONTENT when deleting an existing menu item by ID")
    void shouldReturnNoContentWhenDeletingExistingMenuItem() throws Exception {
        Long itemId = 1L;
        doNothing().when(deleteMenuItemByIdUseCase).execute(itemId);

        mockMvc.perform(delete("/api/v1/menu-items/{id}", itemId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return OK and menu item found by ID")
    void shouldReturnOkAndMenuItemWhenFindingByExistingId() throws Exception {
        Long itemId = 1L;
        MenuItem menuItem = MenuItem.builder()
                .id(itemId)
                .name("Truffle Pasta")
                .description("Delicious pasta")
                .price(new BigDecimal("25.50"))
                .availableInRestaurantOnly(true)
                .build();

        when(getMenuItemByIdUseCase.execute(itemId)).thenReturn(menuItem);

        mockMvc.perform(get("/api/v1/menu-items/{id}", itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(itemId))
                .andExpect(jsonPath("$.name").value("Truffle Pasta"))
                .andExpect(jsonPath("$.price").value(25.50));
    }

    @Test
    @DisplayName("Should return OK and all found menu items paginated")
    void shouldReturnOkAndPagedMenuItemsWhenListingAllWithPagination() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<MenuItem> page = new PageImpl<>(Collections.emptyList(), pageable, 0);

        when(getMenuItemsUseCase.execute(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/menu-items")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    @DisplayName("Should return NO_CONTENT when updating menu item of given ID")
    void shouldReturnNoContentWhenUpdatingMenuItemSuccessfully() throws Exception {
        Long itemId = 1L;
        MenuItemRequest request = new MenuItemRequest(
                "Updated Pasta",
                "Updated Description",
                new BigDecimal("30.00"),
                false,
                "/app/shared_files/photos/dishes/8315732.jpg"
        );

        MenuItem updatedMenuItem = MenuItem.builder()
                .name("Updated Pasta")
                .description("Updated Description")
                .price(new BigDecimal("30.00"))
                .availableInRestaurantOnly(false)
                .photo("/app/shared_files/photos/dishes/8315732.jpg")
                .build();

        when(updateMenuItemUseCase.execute(eq(itemId), any(MenuItemRequest.class)))
                .thenReturn(Optional.of(updatedMenuItem));

        mockMvc.perform(put("/api/v1/menu-items/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isNoContent());
    }
}

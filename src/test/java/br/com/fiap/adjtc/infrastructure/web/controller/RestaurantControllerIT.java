package br.com.fiap.adjtc.infrastructure.web.controller;

import br.com.fiap.adjtc.application.usecase.*;
import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.infrastructure.web.dto.RestaurantRequest;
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

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RestaurantController.class)
@DisplayName("RestaurantController")
class RestaurantControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateRestaurantUseCase createRestaurantUseCase;

    @MockitoBean
    private DeleteRestaurantByIdUseCase deleteRestaurantByIdUseCase;

    @MockitoBean
    private GetRestaurantByIdUseCase getRestaurantByIdUseCase;

    @MockitoBean
    private GetRestaurantsUseCase getRestaurantsUseCase;

    @MockitoBean
    private UpdateRestaurantUseCase updateRestaurantUseCase;

    private String asJsonString(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Test
    @DisplayName("Should return CREATED when creating valid restaurant")
    void shouldReturnCreatedWhenCreatingValidRestaurant() throws Exception {
        RestaurantRequest request = new RestaurantRequest(
                "The Gourmet Kitchen",
                "123 Culinary Road",
                "Italian",
                "09:00-22:00",
                1L
        );

        when(createRestaurantUseCase.execute(any(RestaurantRequest.class))).thenReturn(any(Restaurant.class));

        mockMvc.perform(post("/api/v1/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should return NO_CONTENT when deleting restaurant by ID")
    void shouldReturnNoContentWhenDeletingExistingRestaurant() throws Exception {
        Long restaurantId = 1L;
        doNothing().when(deleteRestaurantByIdUseCase).execute(restaurantId);

        mockMvc.perform(delete("/api/v1/restaurants/{id}", restaurantId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return OK and restaurant found by ID")
    void shouldReturnOkAndRestaurantWhenFindingByExistingId() throws Exception {
        Long restaurantId = 1L;
        Restaurant restaurant = Restaurant.builder()
                .id(restaurantId)
                .name("The Gourmet Kitchen")
                .address("123 Culinary Road")
                .cuisineType("Italian")
                .openingHours("09:00-22:00")
                .build();

        when(getRestaurantByIdUseCase.execute(restaurantId)).thenReturn(restaurant);

        mockMvc.perform(get("/api/v1/restaurants/{id}", restaurantId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(restaurantId))
                .andExpect(jsonPath("$.name").value("The Gourmet Kitchen"))
                .andExpect(jsonPath("$.cuisineType").value("Italian"));
    }

    @Test
    @DisplayName("Should return OK and all found restaurants paginated")
    void shouldReturnOkAndPagedRestaurantsWhenListingAllWithPagination() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Restaurant> page = new PageImpl<>(Collections.emptyList(), pageable, 0);

        when(getRestaurantsUseCase.execute(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/restaurants")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    @DisplayName("Should return NO_CONTENT when updating restaurant by ID")
    void shouldReturnNoContentWhenUpdatingRestaurantSuccessfully() throws Exception {
        Long restaurantId = 1L;
        RestaurantRequest request = new RestaurantRequest(
                "Updated Name",
                "Updated Address",
                "French",
                "10:00-23:00",
                1L
        );

        User user = User.builder().id(1L).build();
        Restaurant updatedRestaurant = Restaurant.builder()
                .name("Updated Name")
                .address("Updated Address")
                .cuisineType("French")
                .openingHours("10:00-23:00")
                .owner(user)
                .build();

        when(updateRestaurantUseCase.execute(eq(restaurantId), any(RestaurantRequest.class)))
                .thenReturn(Optional.of(updatedRestaurant));

        mockMvc.perform(put("/api/v1/restaurants/{id}", restaurantId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isNoContent());
    }
}

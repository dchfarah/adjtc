package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.RestaurantRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetRestaurantsUseCase")
class GetRestaurantsUseCaseTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private GetRestaurantsUseCase getRestaurantsUseCase;

    @Test
    @DisplayName("Should return a paginated list of restaurants with owners")
    void shouldReturnPaginatedRestaurants() {
        Pageable pageable = PageRequest.of(0, 5);

        User owner = User.builder()
                .id(1L)
                .name("Alice Owner")
                .login("alice_o")
                .build();

        Restaurant restaurant1 = Restaurant.builder()
                .id(101L)
                .name("Pizza Palace")
                .address("123 Mozzarella Blvd")
                .owner(owner)
                .build();

        Restaurant restaurant2 = Restaurant.builder()
                .id(102L)
                .name("Burger Barn")
                .address("456 Cheddar Lane")
                .owner(owner)
                .build();

        List<Restaurant> restaurants = List.of(restaurant1, restaurant2);
        Page<Restaurant> mockPage = new PageImpl<>(restaurants, pageable, restaurants.size());

        when(restaurantRepository.findAll(pageable)).thenReturn(mockPage);

        Page<Restaurant> result = getRestaurantsUseCase.execute(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).containsExactly(restaurant1, restaurant2);
        assertThat(result.getTotalElements()).isEqualTo(2);

        assertThat(result.getContent().getFirst().getOwner().getName()).isEqualTo("Alice Owner");

        verify(restaurantRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Should return an empty page when no restaurants exist")
    void shouldReturnEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);
        when(restaurantRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

        Page<Restaurant> result = getRestaurantsUseCase.execute(pageable);

        assertThat(result.isEmpty()).isTrue();
        assertThat(result.getTotalElements()).isZero();
        verify(restaurantRepository).findAll(pageable);
    }
}
package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.RestaurantRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetRestaurantByIdUseCase")
class GetRestaurantByIdUseCaseTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private GetRestaurantByIdUseCase getRestaurantByIdUseCase;

    @Test
    @DisplayName("Should return restaurant when id exists")
    void shouldReturnRestaurantSuccessfully() {
        Long restaurantId = 1L;

        User owner = User.builder()
                .id(10L)
                .name("John Doe")
                .email("john@example.com")
                .login("hverey2")
                .build();

        Restaurant mockRestaurant = Restaurant.builder()
                .id(restaurantId)
                .name("The Coding Grill")
                .address("123 Tech Lane")
                .cuisineType("Italian")
                .owner(owner)
                .build();

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(mockRestaurant));

        Restaurant result = getRestaurantByIdUseCase.execute(restaurantId);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(mockRestaurant); // Verifies all fields due to @EqualsAndHashCode
        assertThat(result.getOwner().getLogin()).isEqualTo("hverey2");

        verify(restaurantRepository).findById(restaurantId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restaurant does not exist")
    void shouldThrowExceptionWhenIdDoesNotExist() {
        Long invalidId = 99L;
        when(restaurantRepository.findById(invalidId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getRestaurantByIdUseCase.execute(invalidId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Restaurant not found: 99");
    }
}
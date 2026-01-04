package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.domain.repository.RestaurantRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeleteRestaurantByIdUseCase")
class DeleteRestaurantByIdUseCaseTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private DeleteRestaurantByIdUseCase deleteRestaurantByIdUseCase;

    @Test
    @DisplayName("Should delete restaurant successfully when id exists")
    void shouldDeleteRestaurantSuccessfully() {
        Long restaurantId = 1L;
        Restaurant existingRestaurant = new Restaurant();
        existingRestaurant.setId(restaurantId);

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(existingRestaurant));

        deleteRestaurantByIdUseCase.execute(restaurantId);

        verify(restaurantRepository).findById(restaurantId);
        verify(restaurantRepository).deleteById(restaurantId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restaurant id does not exist")
    void shouldThrowExceptionWhenIdDoesNotExist() {
        Long restaurantId = 99L;
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deleteRestaurantByIdUseCase.execute(restaurantId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Restaurant not found: 99");

        verify(restaurantRepository, never()).deleteById(anyLong());
    }
}

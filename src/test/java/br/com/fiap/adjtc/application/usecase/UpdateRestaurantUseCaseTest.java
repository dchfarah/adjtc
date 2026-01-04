package br.com.fiap.adjtc.application.usecase;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import br.com.fiap.adjtc.application.usecase.exceptions.OwnerRequiredException;
import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.RestaurantRepository;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.RestaurantRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("UpdateRestaurantUseCaseTest")
class UpdateRestaurantUseCaseTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UpdateRestaurantUseCase updateRestaurantUseCase;

    private RestaurantRequest request;
    private final Long restaurantId = 1L;

    @BeforeEach
    void setUp() {
        request = new RestaurantRequest(
                "New Name",
                "New Address",
                "Italian",
                "09:00-22:00",
                1L
        );
    }

    @Test
    void shouldUpdateAndReturnRestaurantWhenUserIsOwner() {
        User owner = mock(User.class);
        UserType type = mock(UserType.class);
        Restaurant existingRestaurant = new Restaurant();

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(existingRestaurant));
        when(userRepository.findById(restaurantId)).thenReturn(Optional.of(owner));
        when(owner.getUserType()).thenReturn(type);
        when(type.getName()).thenReturn("OWNER");
        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(i -> i.getArguments()[0]);

        Optional<Restaurant> result = updateRestaurantUseCase.execute(restaurantId, request);

        assertTrue(result.isPresent());
        assertEquals("New Name", result.get().getName());
        assertEquals(owner, result.get().getOwner());
        verify(restaurantRepository).save(any(Restaurant.class));
    }

    @Test
    void shouldThrowResourceNotFoundWhenRestaurantDoesNotExist() {
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                updateRestaurantUseCase.execute(restaurantId, request)
        );

        verify(restaurantRepository, never()).save(any());
    }

    @Test
    void shouldThrowOwnerRequiredExceptionWhenUserIsNotOwner() {
        User customer = mock(User.class);
        UserType type = mock(UserType.class);

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(new Restaurant()));
        when(userRepository.findById(restaurantId)).thenReturn(Optional.of(customer));
        when(customer.getUserType()).thenReturn(type);
        when(type.getName()).thenReturn("CLIENT"); // Not OWNER


        assertThrows(OwnerRequiredException.class, () ->
                updateRestaurantUseCase.execute(restaurantId, request)
        );

        verify(restaurantRepository, never()).save(any());
    }
}

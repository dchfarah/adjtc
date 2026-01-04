package br.com.fiap.adjtc.application.usecase;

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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateRestaurantUseCase")
class CreateRestaurantUseCaseTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CreateRestaurantUseCase createRestaurantUseCase;

    private User ownerUser;
    private User clientUser;
    private RestaurantRequest validRequest;

    @BeforeEach
    void setUp() {
        UserType ownerType = new UserType(1L, "OWNER");
        ownerUser = new User();
        ownerUser.setId(10L);
        ownerUser.setUserType(ownerType);

        UserType clientType = new UserType(2L, "CLIENT");
        clientUser = new User();
        clientUser.setId(11L);
        clientUser.setUserType(clientType);

        validRequest = new RestaurantRequest(
                "The Coding Cafe",
                "123 Dev Street",
                "Italian",
                "09:00-22:00",
                10L
        );
    }

    @Test
    @DisplayName("Should create restaurant successfully when user is an OWNER")
    void shouldCreateRestaurantSuccessfully() {
        when(userRepository.findById(10L)).thenReturn(Optional.of(ownerUser));
        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(invocation -> {
            Restaurant restaurant = invocation.getArgument(0);
            restaurant.setId(1L);
            return restaurant;
        });

        Restaurant created = createRestaurantUseCase.execute(validRequest);

        assertThat(created).isNotNull();
        assertThat(created.getName()).isEqualTo("The Coding Cafe");
        assertThat(created.getOwner()).isEqualTo(ownerUser);
        verify(restaurantRepository).save(any(Restaurant.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user does not exist")
    void shouldThrowExceptionWhenUserNotFound() {
        when(userRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> createRestaurantUseCase.execute(validRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found: 10");
        verify(restaurantRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw OwnerRequiredException when user type is not OWNER")
    void shouldThrowExceptionWhenUserIsNotOwner() {
        var invalidRequest = new RestaurantRequest(
                "The Coding Cafe", "123 Dev Street", "Italian", "09:00-22:00", 11L
        );
        when(userRepository.findById(11L)).thenReturn(Optional.of(clientUser));

        assertThatThrownBy(() -> createRestaurantUseCase.execute(invalidRequest))
                .isInstanceOf(OwnerRequiredException.class)
                .hasMessageContaining("is not of type OWNER");
        verify(restaurantRepository, never()).save(any());
    }
}

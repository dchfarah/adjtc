package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.UserChangeUserTypeRequest;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChangeUserTypeUseCase")
class ChangeUserTypeUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserTypeRepository userTypeRepository;

    @InjectMocks
    private ChangeUserTypeUseCase changeUserTypeUseCase;

    private User existingUser;
    private UserType clientType;
    private UserType ownerType;

    @BeforeEach
    void setUp() {
        clientType = new UserType(2L, "CLIENT");
        ownerType = new UserType(1L, "OWNER");

        existingUser = new User();
        existingUser.setLogin("hverey2");
        existingUser.setUserType(clientType);
    }

    @Test
    @DisplayName("Should change user type successfully when types are different")
    void shouldChangeUserTypeSuccessfully() {
        var request = new UserChangeUserTypeRequest("hverey2", "OWNER");

        when(userRepository.findByLogin("hverey2")).thenReturn(Optional.of(existingUser));
        when(userTypeRepository.findByName("OWNER")).thenReturn(Optional.of(ownerType));

        changeUserTypeUseCase.execute(request);

        assertThat(existingUser.getUserType()).isEqualTo(ownerType);
        assertThat(existingUser.getUserType().getName()).isEqualTo("OWNER");
        verify(userRepository).save(existingUser);
    }

    @Test
    @DisplayName("Should return early and not call repository if types are the same")
    void shouldReturnEarlyIfTypeIsSame() {
        var sameTypeRequest = new UserChangeUserTypeRequest("hverey2", "CLIENT");

        when(userRepository.findByLogin("hverey2")).thenReturn(Optional.of(existingUser));

        changeUserTypeUseCase.execute(sameTypeRequest);

        verify(userTypeRepository, never()).findByName(anyString());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when user is not found")
    void shouldThrowExceptionWhenUserNotFound() {
        var request = new UserChangeUserTypeRequest("nonExistingUser", "OWNER");
        when(userRepository.findByLogin("nonExistingUser")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> changeUserTypeUseCase.execute(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found: nonExistingUser");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when new user type does not exist in database")
    void shouldThrowExceptionWhenUserTypeNotFound() {
        var request = new UserChangeUserTypeRequest("hverey2", "NON_EXISTING_USER_TYPE");

        when(userRepository.findByLogin("hverey2")).thenReturn(Optional.of(existingUser));
        when(userTypeRepository.findByName("NON_EXISTING_USER_TYPE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> changeUserTypeUseCase.execute(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User type not found: NON_EXISTING_USER_TYPE");

        verify(userRepository, never()).save(any());
    }
}

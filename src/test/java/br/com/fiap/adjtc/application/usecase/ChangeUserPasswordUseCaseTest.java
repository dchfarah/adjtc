package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.InvalidCredentialsException;
import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.UserChangePasswordRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChangeUserPasswordUseCase")
class ChangeUserPasswordUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ChangeUserPasswordUseCase changeUserPasswordUseCase;

    private User existingUser;
    private UserChangePasswordRequest validRequest;

    private final String encodedPassword = "password";

    @BeforeEach
    void setUp() {
        existingUser = new User();
        existingUser.setLogin("hverey2");
        existingUser.setPassword(encodedPassword);

        validRequest = new UserChangePasswordRequest(
                "hverey2",
                "password",
                "new_password"
        );
    }

    @Test
    @DisplayName("Should change password successfully when credentials are valid")
    void shouldChangePasswordSuccessfully() {
        when(userRepository.findByLogin("hverey2")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("password", encodedPassword)).thenReturn(true);
        when(passwordEncoder.encode("new_password")).thenReturn("encodedNewPassword");

        changeUserPasswordUseCase.execute(validRequest);

        assertThat(existingUser.getPassword()).isEqualTo("encodedNewPassword");
        verify(userRepository).save(existingUser);
    }

    @Test
    @DisplayName("Should throw exception when user is not found")
    void shouldThrowExceptionWhenUserNotFound() {
        when(userRepository.findByLogin(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> changeUserPasswordUseCase.execute(validRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found: hverey2");

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when current password does not match")
    void shouldThrowExceptionWhenPasswordDoesNotMatch() {
        when(userRepository.findByLogin("hverey2")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThatThrownBy(() -> changeUserPasswordUseCase.execute(validRequest))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Incorrect credentials");

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any());
    }
}

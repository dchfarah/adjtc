package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.UserCredentialsRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("CheckUserCredentialsIsValidUseCase")
class CheckUserCredentialsIsValidUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CheckUserCredentialsIsValidUseCase checkUserCredentialsIsValidUseCase;

    private User existingUser;
    private final PasswordEncoder realBcryptEncoder = new BCryptPasswordEncoder();

    private final String rawPassword = "password";

    @BeforeEach
    void setUp() {
        String hashedDatabasePassword = realBcryptEncoder.encode(rawPassword);

        existingUser = new User();
        existingUser.setLogin("hverey2");
        existingUser.setPassword(hashedDatabasePassword);
    }

    @Test
    @DisplayName("Should return true when BCrypt hash matches raw password")
    void shouldReturnTrueWhenCredentialsAreValid() {
        var request = new UserCredentialsRequest("hverey2", rawPassword);
        when(userRepository.findByLogin("hverey2")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(anyString(), anyString()))
                .thenAnswer(inv -> realBcryptEncoder.matches(inv.getArgument(0), inv.getArgument(1)));

        boolean isValid = checkUserCredentialsIsValidUseCase.execute(request);
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("Should return false when password does not match BCrypt hash")
    void shouldReturnFalseWhenPasswordIsIncorrect() {
        var request = new UserCredentialsRequest("hverey2", "incorrect_password");
        when(userRepository.findByLogin("hverey2")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(anyString(), anyString()))
                .thenAnswer(inv -> realBcryptEncoder.matches(inv.getArgument(0), inv.getArgument(1)));

        boolean isValid = checkUserCredentialsIsValidUseCase.execute(request);
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should return false immediately if user login does not exist")
    void shouldReturnFalseWhenUserNotFound() {
        var request = new UserCredentialsRequest("nonExistingLogin", rawPassword);
        when(userRepository.findByLogin("nonExistingLogin")).thenReturn(Optional.empty());

        boolean isValid = checkUserCredentialsIsValidUseCase.execute(request);
        assertThat(isValid).isFalse();
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
}

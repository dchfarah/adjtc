package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.EmailAlreadyInUseException;
import br.com.fiap.adjtc.application.usecase.exceptions.LoginAlreadyInUseException;
import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.UserRequest;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateUserUseCase")
class CreateUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserTypeRepository userTypeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CreateUserUseCase createUserUseCase;

    private UserRequest validRequest;
    private UserType clientUserType;

    private final PasswordEncoder realBcryptEncoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        clientUserType = new UserType(2L, "CLIENT");

        validRequest = new UserRequest(
                "Horten Verey",
                "hverey2@china.com.cn",
                "hverey2",
                "password",
                "73 Forest Run Trail",
                "CLIENT"
        );
    }

    @Test
    @DisplayName("Should create user successfully with valid data")
    void shouldCreateUserSuccessfully() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByLogin(anyString())).thenReturn(false);
        when(userTypeRepository.findByName("CLIENT")).thenReturn(Optional.of(clientUserType));

        when(passwordEncoder.encode(anyString()))
                .thenAnswer(inv -> realBcryptEncoder.encode(inv.getArgument(0)));

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(3L);
            return user;
        });

        User createdUser = createUserUseCase.execute(validRequest);

        assertThat(createdUser).isNotNull();
        assertThat(createdUser.getUserType()).isEqualTo(clientUserType);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when email is already in use")
    void shouldThrowExceptionWhenEmailAlreadyInUse() {
        when(userRepository.existsByEmail("hverey2@china.com.cn")).thenReturn(true);

        assertThatThrownBy(() -> createUserUseCase.execute(validRequest))
                .isInstanceOf(EmailAlreadyInUseException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when login is already in use")
    void shouldThrowExceptionWhenLoginAlreadyInUse() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByLogin("hverey2")).thenReturn(true);

        assertThatThrownBy(() -> createUserUseCase.execute(validRequest))
                .isInstanceOf(LoginAlreadyInUseException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when user type is not found")
    void shouldThrowExceptionWhenUserTypeNotFound() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByLogin(anyString())).thenReturn(false);
        when(userTypeRepository.findByName("NON_EXISTENT_USER_TYPE")).thenReturn(Optional.empty());

        var invalidRequest = new UserRequest(
                "Horten Verey",
                "hverey2@china.com.cn",
                "hverey2",
                "password",
                "73 Forest Run Trail",
                "NON_EXISTENT_USER_TYPE"
        );

        assertThatThrownBy(() -> createUserUseCase.execute(invalidRequest))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

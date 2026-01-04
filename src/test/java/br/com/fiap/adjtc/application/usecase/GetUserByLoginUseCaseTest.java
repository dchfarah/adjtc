package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetUserByLoginUseCase")
class GetUserByLoginUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private GetUserByLoginUseCase getUserByLoginUseCase;

    @Test
    @DisplayName("Should return user when login exists")
    void shouldReturnUserWhenLoginExists() {
        String login = "hverey2";
        UserType type = new UserType(1L, "OWNER");

        User mockUser = User.builder()
                .id(1L)
                .login(login)
                .name("Hverey")
                .email("hverey@example.com")
                .userType(type)
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findByLogin(login)).thenReturn(Optional.of(mockUser));

        User result = getUserByLoginUseCase.execute(login);

        assertThat(result).isNotNull();
        assertThat(result.getLogin()).isEqualTo(login);
        assertThat(result.getUserType().getName()).isEqualTo("OWNER");
        assertThat(result).isEqualTo(mockUser);

        verify(userRepository).findByLogin(login);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when login does not exist")
    void shouldThrowExceptionWhenLoginNotFound() {
        String unknownLogin = "non_existent_user";
        when(userRepository.findByLogin(unknownLogin)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getUserByLoginUseCase.execute(unknownLogin))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found: non_existent_user");
    }
}

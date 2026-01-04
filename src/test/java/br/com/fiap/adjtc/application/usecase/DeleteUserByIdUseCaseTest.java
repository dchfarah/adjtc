package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.UserRepository;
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
@DisplayName("DeleteUserByIdUseCase")
class DeleteUserByIdUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DeleteUserByIdUseCase deleteUserByIdUseCase;

    @Test
    @DisplayName("Should delete user successfully when id exists")
    void shouldDeleteUserSuccessfully() {
        Long userId = 1L;
        User existingUser = new User();
        existingUser.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        deleteUserByIdUseCase.execute(userId);

        verify(userRepository).findById(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user id does not exist")
    void shouldThrowExceptionWhenIdDoesNotExist() {
        Long userId = 99L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deleteUserByIdUseCase.execute(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found: 99");

        verify(userRepository, never()).deleteById(anyLong());
    }
}

package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.UserUpdateRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UpdateUserUseCaseTest")
class UpdateUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserTypeRepository userTypeRepository;

    @InjectMocks
    private UpdateUserUseCase updateUserUseCase;

    @Test
    @DisplayName("Should successfully update user when user and type exist")
    void shouldUpdateUserSuccessfully() {
        Long userId = 1L;
        UserUpdateRequest request = new UserUpdateRequest("John Doe", "Street A", "OWNER");

        User existingUser = User.builder()
                .id(userId)
                .email("john@example.com")
                .login("jdoe")
                .password("secret")
                .build();

        UserType adminType = new UserType(1L, "OWNER");

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userTypeRepository.findByName("OWNER")).thenReturn(Optional.of(adminType));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<User> result = updateUserUseCase.execute(userId, request);

        assertTrue(result.isPresent());
        User updated = result.get();
        assertEquals("John Doe", updated.getName());
        assertEquals("Street A", updated.getAddress());
        assertEquals("OWNER", updated.getUserType().getName());
        // Ensure sensitive fields weren't changed
        assertEquals("john@example.com", updated.getEmail());

        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user does not exist")
    void shouldThrowExceptionWhenUserNotFound() {
        Long userId = 1L;
        UserUpdateRequest request = new UserUpdateRequest("John", "Address", "OWNER");
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            updateUserUseCase.execute(userId, request);
        });

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user type does not exist")
    void shouldThrowExceptionWhenUserTypeNotFound() {
        Long userId = 1L;
        UserUpdateRequest request = new UserUpdateRequest("John", "Address", "INVALID_TYPE");
        User existingUser = User.builder().id(userId).build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userTypeRepository.findByName("INVALID_TYPE")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            updateUserUseCase.execute(userId, request);
        });
    }
}

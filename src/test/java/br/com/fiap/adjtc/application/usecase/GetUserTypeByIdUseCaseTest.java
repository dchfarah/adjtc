package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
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
@DisplayName("GetUserTypeByIdUseCaseTest")
class GetUserTypeByIdUseCaseTest {

    @Mock
    private UserTypeRepository userTypeRepository;

    @InjectMocks
    private GetUserTypeByIdUseCase getUserTypeByIdUseCase;

    @Test
    @DisplayName("Should return UserType when ID exists")
    void shouldReturnUserTypeWhenIdExists() {
        Long userId = 1L;
        UserType expectedUserType = new UserType(userId, "OWNER");
        when(userTypeRepository.findById(userId)).thenReturn(Optional.of(expectedUserType));

        UserType result = getUserTypeByIdUseCase.execute(userId);

        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals("OWNER", result.getName());
        verify(userTypeRepository, times(1)).findById(userId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when ID does not exist")
    void shouldThrowExceptionWhenIdDoesNotExist() {
        Long userId = 99L;
        when(userTypeRepository.findById(userId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            getUserTypeByIdUseCase.execute(userId);
        });

        assertEquals("User type not found: 99", exception.getMessage());
        verify(userTypeRepository, times(1)).findById(userId);
    }
}

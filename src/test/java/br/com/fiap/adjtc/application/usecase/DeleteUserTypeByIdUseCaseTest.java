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

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeleteUserTypeByIdUseCase")
class DeleteUserTypeByIdUseCaseTest {

    @Mock
    private UserTypeRepository userTypeRepository;

    @InjectMocks
    private DeleteUserTypeByIdUseCase deleteUserTypeByIdUseCase;

    @Test
    @DisplayName("Should delete user type successfully when id exists")
    void shouldDeleteUserTypeSuccessfully() {
        Long typeId = 1L;
        UserType existingType = new UserType(typeId, "OWNER");

        when(userTypeRepository.findById(typeId)).thenReturn(Optional.of(existingType));

        deleteUserTypeByIdUseCase.execute(typeId);

        verify(userTypeRepository).findById(typeId);
        verify(userTypeRepository).deleteById(typeId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user type id does not exist")
    void shouldThrowExceptionWhenIdDoesNotExist() {
        Long typeId = 99L;
        when(userTypeRepository.findById(typeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deleteUserTypeByIdUseCase.execute(typeId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User type not found: 99");

        verify(userTypeRepository, never()).deleteById(anyLong());
    }
}

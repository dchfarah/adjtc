package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.UserTypeNameAlreadyExistsException;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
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
@DisplayName("CreateUserTypeUseCase")
class CreateUserTypeUseCaseTest {

    @Mock
    private UserTypeRepository userTypeRepository;

    @InjectMocks
    private CreateUserTypeUseCase createUserTypeUseCase;

    @Test
    @DisplayName("Should create user type successfully when name is unique")
    void shouldCreateUserTypeSuccessfully() {
        UserType newUserType = new UserType(null, "CHEF");

        when(userTypeRepository.findByName("CHEF")).thenReturn(Optional.empty());
        when(userTypeRepository.save(any(UserType.class))).thenAnswer(invocation -> {
            UserType savedType = invocation.getArgument(0);
            savedType.setId(3L);
            return savedType;
        });

        UserType result = createUserTypeUseCase.execute(newUserType);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(3L);
        assertThat(result.getName()).isEqualTo("CHEF");
        verify(userTypeRepository).save(newUserType);
    }

    @Test
    @DisplayName("Should throw exception when user type name already exists")
    void shouldThrowExceptionWhenNameAlreadyExists() {
        UserType duplicateType = new UserType(null, "OWNER");
        UserType existingType = new UserType(1L, "OWNER");

        when(userTypeRepository.findByName("OWNER")).thenReturn(Optional.of(existingType));

        assertThatThrownBy(() -> createUserTypeUseCase.execute(duplicateType))
                .isInstanceOf(UserTypeNameAlreadyExistsException.class)
                .hasMessageContaining("User type name (OWNER) is already registered");

        verify(userTypeRepository, never()).save(any());
    }
}
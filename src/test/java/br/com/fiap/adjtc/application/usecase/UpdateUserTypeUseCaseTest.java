package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.UserTypeRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UpdateUserTypeUseCaseTest")
class UpdateUserTypeUseCaseTest {

    @Mock
    private UserTypeRepository userTypeRepository;

    @InjectMocks
    private UpdateUserTypeUseCase updateUseCase;

    @Test
    @DisplayName("Should update user type when ID exists")
    void shouldUpdateUserTypeWhenIdExists() {
        Long id = 1L;
        UserTypeRequest request = new UserTypeRequest("ADMIN");
        UserType existingUserType = UserType.builder().id(id).name("OWNER").build();

        when(userTypeRepository.findById(id)).thenReturn(Optional.of(existingUserType));
        when(userTypeRepository.save(any(UserType.class))).thenAnswer(i -> i.getArguments()[0]);

        Optional<UserType> result = updateUseCase.execute(id, request);

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("ADMIN");
        verify(userTypeRepository).save(any(UserType.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when ID does not exist")
    void shouldThrowExceptionWhenIdNotFound() {
        Long id = 99L;
        UserTypeRequest request = new UserTypeRequest("Admin");
        when(userTypeRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateUseCase.execute(id, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User type not found: 99");

        verify(userTypeRepository, never()).save(any());
    }
}

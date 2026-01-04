package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetUserTypesUseCaseTest")
class GetUserTypesUseCaseTest {

    @Mock
    private UserTypeRepository userTypeRepository;

    @InjectMocks
    private GetUserTypesUseCase getUserTypesUseCase;

    @Test
    void shouldReturnListOfUserTypes() {
        UserType owner = new UserType(1L, "OWNER");
        UserType client = new UserType(2L, "CLIENT");
        when(userTypeRepository.findAll()).thenReturn(Arrays.asList(owner, client));

        List<UserType> result = getUserTypesUseCase.execute();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(UserType::getName)
                .containsExactly("OWNER", "CLIENT");

        verify(userTypeRepository, times(1)).findAll();
    }
}

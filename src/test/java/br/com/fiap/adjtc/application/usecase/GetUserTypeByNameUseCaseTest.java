package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import org.junit.jupiter.api.BeforeEach;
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
@DisplayName("GetUserTypeByNameUseCaseTest")
class GetUserTypeByNameUseCaseTest {

    @Mock
    private UserTypeRepository userTypeRepository;

    @InjectMocks
    private GetUserTypeByNameUseCase getUserTypeByNameUseCase;

    private final String VALID_NAME = "OWNER";
    private UserType mockUserType;

    @BeforeEach
    void setUp() {
        mockUserType = new UserType();
        mockUserType.setName(VALID_NAME);
    }

    @Test
    void execute_ShouldReturnUserType_WhenNameExists() {
        when(userTypeRepository.findByName(VALID_NAME))
                .thenReturn(Optional.of(mockUserType));

        UserType result = getUserTypeByNameUseCase.execute(VALID_NAME);

        assertNotNull(result);
        assertEquals(VALID_NAME, result.getName());
        verify(userTypeRepository, times(1)).findByName(VALID_NAME);
    }

    @Test
    void execute_ShouldThrowResourceNotFoundException_WhenNameDoesNotExist() {
        String nonExistentName = "nonExistingName";
        when(userTypeRepository.findByName(nonExistentName))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> getUserTypeByNameUseCase.execute(nonExistentName)
        );

        assertTrue(exception.getMessage().contains(nonExistentName));
        verify(userTypeRepository, times(1)).findByName(nonExistentName);
    }
}

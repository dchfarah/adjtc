package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetUsersByNameUseCase")
class GetUsersByNameUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private GetUsersByNameUseCase getUsersByNameUseCase;

    @Test
    @DisplayName("Should return a list of users when name matches")
    void shouldReturnUsersListWhenNameMatches() {
        String searchName = "John Doe";

        User user1 = User.builder()
                .id(1L)
                .name(searchName)
                .login("jdoe1")
                .email("john1@example.com")
                .build();

        User user2 = User.builder()
                .id(2L)
                .name(searchName)
                .login("jdoe2")
                .email("john2@example.com")
                .build();

        List<User> mockUsers = List.of(user1, user2);
        when(userRepository.findByName(searchName)).thenReturn(mockUsers);

        List<User> result = getUsersByNameUseCase.execute(searchName);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(user1, user2);
        assertThat(result.getFirst().getName()).isEqualTo(searchName);

        verify(userRepository).findByName(searchName);
    }

    @Test
    @DisplayName("Should return empty list when no users found with given name")
    void shouldReturnEmptyListWhenNoUsersFound() {
        String searchName = "Non Existent";
        when(userRepository.findByName(searchName)).thenReturn(Collections.emptyList());

        List<User> result = getUsersByNameUseCase.execute(searchName);

        assertThat(result).isEmpty();
        verify(userRepository).findByName(searchName);
    }
}
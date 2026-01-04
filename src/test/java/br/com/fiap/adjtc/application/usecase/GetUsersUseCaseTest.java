package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetUsersUseCase")
class GetUsersUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private GetUsersUseCase getUsersUseCase;

    @Test
    @DisplayName("Should return a paginated list of users with their roles")
    void shouldReturnPaginatedUsers() {
        Pageable pageable = PageRequest.of(0, 2);
        UserType clientType = new UserType(1L, "CLIENT");

        User user1 = User.builder()
                .id(1L)
                .name("Alice")
                .login("alice_dev")
                .userType(clientType)
                .createdAt(LocalDateTime.now())
                .build();

        User user2 = User.builder()
                .id(2L)
                .name("Bob")
                .login("bob_dev")
                .userType(clientType)
                .createdAt(LocalDateTime.now())
                .build();

        List<User> users = List.of(user1, user2);
        Page<User> mockPage = new PageImpl<>(users, pageable, users.size());

        when(userRepository.findAll(pageable)).thenReturn(mockPage);

        Page<User> result = getUsersUseCase.execute(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).containsExactly(user1, user2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent().getFirst().getUserType().getName()).isEqualTo("CLIENT");
        assertThat(result.getNumber()).isEqualTo(0);

        verify(userRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Should return an empty page when no users exist")
    void shouldReturnEmptyPage() {
        Pageable pageable = PageRequest.of(5, 10);
        when(userRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

        Page<User> result = getUsersUseCase.execute(pageable);

        assertThat(result.isEmpty()).isTrue();
        assertThat(result.getTotalElements()).isZero();
        verify(userRepository).findAll(pageable);
    }
}

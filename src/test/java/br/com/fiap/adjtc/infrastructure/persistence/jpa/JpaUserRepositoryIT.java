package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.infrastructure.config.TestcontainersConfiguration;
import br.com.fiap.adjtc.infrastructure.mapper.UserMapper;
import br.com.fiap.adjtc.infrastructure.mapper.UserTypeMapper;
import br.com.fiap.adjtc.infrastructure.persistence.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({
        JpaUserRepository.class,
        UserMapper.class,
        UserTypeMapper.class,
        TestcontainersConfiguration.class
})
@DisplayName("Persistence Integration: User Repository")
public class JpaUserRepositoryIT {

    @Autowired
    private JpaUserRepository jpaUserRepository;

    @Autowired
    private SpringDataUserRepository springDataRepository;

    @BeforeEach
    void setUp() {
        springDataRepository.deleteAll();
    }

    @Test
    @DisplayName("Should save user and return domain object with ID")
    void shouldSaveUser() {
        UserType userType = UserType.builder().name("CLIENT").build();
        User user = User.builder()
                .name("Alice Smith")
                .email("alice@example.com")
                .login("asmith")
                .password("securePass")
                .address("an address")
                .userType(userType)
                .build();

        User saved = jpaUserRepository.save(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEmail()).isEqualTo("alice@example.com");
        assertThat(springDataRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should find user by ID when it exists")
    void shouldFindById() {
        UserEntity user = UserEntity.builder()
                .name("Bob")
                .login("bob123")
                .email("bob@mail.com")
                .password("123")
                .address("an address")
                .build();
        UserEntity entity = springDataRepository.save(user);

        Optional<User> found = jpaUserRepository.findById(entity.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Bob");
    }

    @Test
    @DisplayName("Should find user by login")
    void shouldFindByLogin() {
        UserEntity user = UserEntity.builder()
                .name("Unique User")
                .login("unique_login")
                .email("u@mail.com")
                .password("unique")
                .address("an address")
                .build();
        springDataRepository.save(user);

        Optional<User> found = jpaUserRepository.findByLogin("unique_login");

        assertThat(found).isPresent();
        assertThat(found.get().getLogin()).isEqualTo("unique_login");
    }

    @Test
    @DisplayName("Should find users by name ignoring case and using partial match")
    void shouldFindByName() {
        UserEntity user1 = UserEntity.builder()
                .name("John Doe")
                .login("j1")
                .email("j1@mail.com")
                .password("password")
                .address("an address")
                .build();
        UserEntity user2 = UserEntity.builder()
                .name("johnny")
                .login("j2")
                .email("j2@mail.com")
                .password("password")
                .address("an address")
                .build();
        UserEntity user3 = UserEntity.builder()
                .name("Alice")
                .login("a1")
                .email("a1@mail.com")
                .password("password")
                .address("an address")
                .build();
        springDataRepository.save(user1);
        springDataRepository.save(user2);
        springDataRepository.save(user3);

        List<User> results = jpaUserRepository.findByName("JOHN");

        assertThat(results).hasSize(2);
        assertThat(results).extracting(User::getName)
                .containsExactlyInAnyOrder("John Doe", "johnny");
    }

    @Test
    @DisplayName("Should return true when email exists")
    void shouldCheckExistByEmail() {
        String email = "exists@test.com";
        UserEntity user = UserEntity.builder()
                .name("a name")
                .email(email)
                .login("test")
                .password("password")
                .address("an address")
                .build();
        springDataRepository.save(user);

        boolean exists = jpaUserRepository.existsByEmail(email);

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should return paginated users")
    void shouldFindAllPaginated() {
        for (int i = 0; i < 5; i++) {
            springDataRepository.save(UserEntity.builder()
                    .name("User " + i)
                    .login("login" + i)
                    .email("email" + i + "@test.com")
                    .password("password" + i)
                    .address("address" + i)
                    .build());
        }

        Page<User> page = jpaUserRepository.findAll(PageRequest.of(0, 3));

        assertThat(page.getContent()).hasSize(3);
        assertThat(page.getTotalElements()).isEqualTo(5);
    }

    @Test
    @DisplayName("Should delete user by ID")
    void shouldDeleteById() {
        UserEntity user = UserEntity.builder()
                .name("To Delete")
                .login("del")
                .email("del@mail.com")
                .password("password")
                .address("del address")
                .build();
        UserEntity entity = springDataRepository.save(user);
        Long id = entity.getId();

        jpaUserRepository.deleteById(id);

        assertThat(springDataRepository.findById(id)).isEmpty();
    }
}

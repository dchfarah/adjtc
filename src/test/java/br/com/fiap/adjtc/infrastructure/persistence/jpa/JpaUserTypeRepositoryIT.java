package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.infrastructure.config.TestcontainersConfiguration;
import br.com.fiap.adjtc.infrastructure.mapper.UserTypeMapper;
import br.com.fiap.adjtc.infrastructure.persistence.entity.UserTypeEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({
        JpaUserTypeRepository.class,
        UserTypeMapper.class,
        TestcontainersConfiguration.class
})
@DisplayName("Persistence Integration: User Type Repository")
class JpaUserTypeRepositoryIT {

    @Autowired
    private JpaUserTypeRepository jpaUserTypeRepository;

    @Autowired
    private SpringDataUserTypeRepository springDataRepository;

    @Autowired
    private JdbcClient jdbcClient;

    @BeforeEach
    void setUp() {
        String sql = """
            DELETE * FROM user_types CASCADE ALL;
        """;
        jdbcClient.sql(sql);
    }

    @Test
    @DisplayName("Should save user type and return domain object with ID")
    void shouldSaveUserType() {
        UserType userType = UserType.builder().name("ADMIN").build();

        UserType saved = jpaUserTypeRepository.save(userType);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("ADMIN");
        assertThat(springDataRepository.count()).isEqualTo(3);
    }

    @Test
    @DisplayName("Should find user type by ID when it exists")
    void shouldFindById() {
        UserTypeEntity entity = springDataRepository.save(
                UserTypeEntity.builder().name("CUSTOMER").build()
        );

        Optional<UserType> found = jpaUserTypeRepository.findById(entity.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("CUSTOMER");
    }

    @Test
    @DisplayName("Should find user type by name")
    void shouldFindByName() {
        String typeName = "MANAGER";
        springDataRepository.save(UserTypeEntity.builder().name(typeName).build());

        Optional<UserType> found = jpaUserTypeRepository.findByName(typeName);

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo(typeName);
    }

    @Test
    @DisplayName("Should return list of all user types")
    void shouldFindAll() {
        springDataRepository.save(UserTypeEntity.builder().name("TYPE_A").build());
        springDataRepository.save(UserTypeEntity.builder().name("TYPE_B").build());

        List<UserType> results = jpaUserTypeRepository.findAll();

        assertThat(results).hasSize(4);
        assertThat(results).extracting(UserType::getName)
                .contains("TYPE_A", "TYPE_B");
    }

    @Test
    @DisplayName("Should delete user type by ID when it exists")
    void shouldDeleteById() {
        UserTypeEntity entity = springDataRepository.save(
                UserTypeEntity.builder().name("GUEST").build()
        );
        Long id = entity.getId();

        jpaUserTypeRepository.deleteById(id);

        assertThat(springDataRepository.findById(id)).isEmpty();
    }
}

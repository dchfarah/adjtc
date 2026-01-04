package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.infrastructure.config.TestcontainersConfiguration;
import br.com.fiap.adjtc.infrastructure.mapper.RestaurantMapper;
import br.com.fiap.adjtc.infrastructure.mapper.UserMapper;
import br.com.fiap.adjtc.infrastructure.mapper.UserTypeMapper;
import br.com.fiap.adjtc.infrastructure.persistence.entity.RestaurantEntity;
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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({
        JpaRestaurantRepository.class,
        RestaurantMapper.class,
        UserMapper.class,
        UserTypeMapper.class,
        TestcontainersConfiguration.class
})
@DisplayName("Persistence Integration: Restaurant Repository")
class JpaRestaurantRepositoryIT {

    @Autowired
    private JpaRestaurantRepository jpaRestaurantRepository;

    @Autowired
    private SpringDataRestaurantRepository springDataRepository;

    @BeforeEach
    void setUp() {
        springDataRepository.deleteAll();
    }

    @Test
    @DisplayName("Should save a restaurant and return the domain object with generated ID")
    void shouldSaveRestaurant() {
        User user = User.builder().id(1L).build();
        Restaurant restaurant = Restaurant.builder()
                .name("The Italian Place")
                .address("123 Pasta St")
                .cuisineType("Italian")
                .owner(user)
                .build();

        Restaurant saved = jpaRestaurantRepository.save(restaurant);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("The Italian Place");
        assertThat(springDataRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should find restaurant by ID when it exists")
    void shouldFindById() {
        UserEntity user = UserEntity.builder().id(1L).build();
        RestaurantEntity entity = new RestaurantEntity(
                null,
                "Cafe Java",
                "Web St",
                "Coffee",
                "8-5",
                user
        );
        RestaurantEntity savedEntity = springDataRepository.save(entity);

        Optional<Restaurant> result = jpaRestaurantRepository.findById(savedEntity.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Cafe Java");
    }

    @Test
    @DisplayName("Should return empty Page when no restaurants exist")
    void shouldReturnEmptyPage() {
        Page<Restaurant> page = jpaRestaurantRepository.findAll(PageRequest.of(0, 10));

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("Should delete restaurant when ID exists")
    void shouldDeleteById() {
        UserEntity user = UserEntity.builder().id(1L).build();
        RestaurantEntity entity = springDataRepository.save(
                new RestaurantEntity(
                        null,
                        "Delete Me",
                        "Addr",
                        "Type",
                        "Hours",
                        user
                )
        );
        Long id = entity.getId();

        jpaRestaurantRepository.deleteById(id);

        assertThat(springDataRepository.findById(id)).isEmpty();
    }
}

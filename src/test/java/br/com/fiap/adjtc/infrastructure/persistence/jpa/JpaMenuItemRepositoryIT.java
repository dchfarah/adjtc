package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.domain.model.MenuItem;
import br.com.fiap.adjtc.infrastructure.config.TestcontainersConfiguration;
import br.com.fiap.adjtc.infrastructure.mapper.MenuItemMapper;
import br.com.fiap.adjtc.infrastructure.persistence.entity.MenuItemEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({
        JpaMenuItemRepository.class,
        MenuItemMapper.class,
        TestcontainersConfiguration.class
})
@DisplayName("Persistence Integration: Menu Item Repository")
class JpaMenuItemRepositoryIT {

    @Autowired
    private JpaMenuItemRepository jpaMenuItemRepository;

    @Autowired
    private SpringDataMenuItemRepository springDataRepository;

    @BeforeEach
    void setUp() {
        springDataRepository.deleteAll();
    }

    @Test
    @DisplayName("Should save a menu item and return the domain object with generated ID")
    void shouldSaveMenuItem() {
        MenuItem menuItem = MenuItem.builder()
                .name("Margherita Pizza")
                .description("Classic tomato and mozzarella")
                .price(new BigDecimal("12.50"))
                .availableInRestaurantOnly(false)
                .photo("/app/shared_files/photos/dishes/8914732.jpg")
                .build();

        MenuItem saved = jpaMenuItemRepository.save(menuItem);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Margherita Pizza");
        assertThat(saved.getPrice()).isEqualByComparingTo("12.50");
        assertThat(springDataRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should find menu item by ID when it exists")
    void shouldFindById() {
        MenuItemEntity entity = MenuItemEntity.builder()
                .name("Pasta Carbonara")
                .description("Creamy egg and bacon pasta")
                .price(new BigDecimal("15.00"))
                .availableInRestaurantOnly(true)
                .build();
        MenuItemEntity savedEntity = springDataRepository.save(entity);

        Optional<MenuItem> result = jpaMenuItemRepository.findById(savedEntity.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Pasta Carbonara");
        assertThat(result.get().isAvailableInRestaurantOnly()).isTrue();
    }

    @Test
    @DisplayName("Should return empty Page when no menu items exist")
    void shouldReturnEmptyPage() {
        Page<MenuItem> page = jpaMenuItemRepository.findAll(PageRequest.of(0, 10));

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("Should delete menu item when ID exists")
    void shouldDeleteById() {
        MenuItemEntity entity = springDataRepository.save(
                MenuItemEntity.builder()
                        .name("Temp Item")
                        .description("To be deleted")
                        .price(BigDecimal.ZERO)
                        .build()
        );
        Long id = entity.getId();

        jpaMenuItemRepository.deleteById(id);

        assertThat(springDataRepository.findById(id)).isEmpty();
    }
}

package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.model.MenuItem;
import br.com.fiap.adjtc.domain.repository.MenuItemRepository;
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

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetMenuItemsUseCase")
class GetMenuItemsUseCaseTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @InjectMocks
    private GetMenuItemsUseCase getMenuItemsUseCase;

    @Test
    @DisplayName("Should return a paginated list of MenuItems using builders")
    void shouldReturnPaginatedMenuItems() {
        Pageable pageable = PageRequest.of(0, 10);

        MenuItem pizza = MenuItem.builder()
                .id(1L)
                .name("Pepperoni Pizza")
                .description("Spicy pepperoni and mozzarella")
                .price(new BigDecimal("18.50"))
                .availableInRestaurantOnly(false)
                .build();

        MenuItem burger = MenuItem.builder()
                .id(2L)
                .name("Classic Burger")
                .description("Beef patty with secret sauce")
                .price(new BigDecimal("12.00"))
                .availableInRestaurantOnly(true)
                .build();

        List<MenuItem> content = List.of(pizza, burger);
        Page<MenuItem> mockPage = new PageImpl<>(content, pageable, content.size());

        when(menuItemRepository.findAll(pageable)).thenReturn(mockPage);

        Page<MenuItem> result = getMenuItemsUseCase.execute(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0)).isEqualTo(pizza);
        assertThat(result.getContent().get(1).getName()).isEqualTo("Classic Burger");
        assertThat(result.getContent().get(1).getPrice()).isEqualByComparingTo("12.00");

        verify(menuItemRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Should return empty Page when no items exist")
    void shouldReturnEmptyPage() {
        Pageable pageable = PageRequest.of(0, 5);
        when(menuItemRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

        Page<MenuItem> result = getMenuItemsUseCase.execute(pageable);

        assertThat(result.isEmpty()).isTrue();
        assertThat(result.getTotalElements()).isZero();
        verify(menuItemRepository).findAll(pageable);
    }
}

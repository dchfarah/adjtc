package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.model.MenuItem;
import br.com.fiap.adjtc.domain.repository.MenuItemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateMenuItemUseCase")
class CreateMenuItemUseCaseTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @InjectMocks
    private CreateMenuItemUseCase createMenuItemUseCase;

    @Test
    @DisplayName("Should save and return the menu item successfully")
    void shouldCreateMenuItemSuccessfully() {
        MenuItem inputItem = new MenuItem();
        inputItem.setName("Margherita Pizza");
        inputItem.setPrice(new BigDecimal("12.50"));
        inputItem.setDescription("Classic tomato and mozzarella");
        inputItem.setAvailableInRestaurantOnly(false);
        inputItem.setPhoto("/app/shared_files/photos/dishes/8985732.jpg");

        when(menuItemRepository.save(any(MenuItem.class))).thenAnswer(invocation -> {
            MenuItem savedItem = invocation.getArgument(0);
            savedItem.setId(100L);
            return savedItem;
        });

        MenuItem result = createMenuItemUseCase.execute(inputItem);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getName()).isEqualTo("Margherita Pizza");
        assertThat(result.getPrice()).isEqualTo(new BigDecimal("12.50"));
        assertThat(result.getDescription()).isEqualTo("Classic tomato and mozzarella");
        assertThat(result.isAvailableInRestaurantOnly()).isEqualTo(false);
        assertThat(result.getPhoto()).isEqualTo("/app/shared_files/photos/dishes/8985732.jpg");

        verify(menuItemRepository).save(inputItem);
    }
}
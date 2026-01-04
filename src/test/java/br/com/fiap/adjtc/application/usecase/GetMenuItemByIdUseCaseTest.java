package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.MenuItem;
import br.com.fiap.adjtc.domain.repository.MenuItemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetMenuItemByIdUseCase")
class GetMenuItemByIdUseCaseTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @InjectMocks
    private GetMenuItemByIdUseCase getMenuItemByIdUseCase;

    @Test
    @DisplayName("Should return menu item when id exists")
    void shouldReturnMenuItemSuccessfully() {
        Long itemId = 1L;

        MenuItem mockItem = MenuItem.builder()
                .id(itemId)
                .name("Cheeseburger")
                .description("Delicious beef burger with cheese")
                .price(new BigDecimal("15.00"))
                .availableInRestaurantOnly(false)
                .photo("/app/shared_files/photos/dishes/3985732.jpg")
                .build();

        when(menuItemRepository.findById(itemId)).thenReturn(Optional.of(mockItem));

        MenuItem result = getMenuItemByIdUseCase.execute(itemId);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(mockItem); // Works because of @EqualsAndHashCode
        assertThat(result.getName()).isEqualTo("Cheeseburger");
        assertThat(result.getPrice()).isEqualByComparingTo("15.00");

        verify(menuItemRepository).findById(itemId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when id does not exist")
    void shouldThrowExceptionWhenIdDoesNotExist() {
        Long itemId = 99L;
        when(menuItemRepository.findById(itemId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getMenuItemByIdUseCase.execute(itemId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Menu item not found: 99");
    }
}
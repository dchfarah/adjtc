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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeleteMenuItemByIdUseCase")
class DeleteMenuItemByIdUseCaseTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @InjectMocks
    private DeleteMenuItemByIdUseCase deleteMenuItemByIdUseCase;

    @Test
    @DisplayName("Should delete menu item successfully when id exists")
    void shouldDeleteMenuItemSuccessfully() {
        Long itemId = 1L;
        MenuItem existingItem = new MenuItem();
        existingItem.setId(itemId);

        when(menuItemRepository.findById(itemId)).thenReturn(Optional.of(existingItem));

        deleteMenuItemByIdUseCase.execute(itemId);

        verify(menuItemRepository).findById(itemId);
        verify(menuItemRepository).deleteById(itemId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when id does not exist")
    void shouldThrowExceptionWhenIdDoesNotExist() {
        Long itemId = 99L;
        when(menuItemRepository.findById(itemId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deleteMenuItemByIdUseCase.execute(itemId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Menu item not found: 99");

        verify(menuItemRepository, never()).deleteById(anyLong());
    }
}
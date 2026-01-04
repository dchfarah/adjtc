package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.MenuItem;
import br.com.fiap.adjtc.domain.repository.MenuItemRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.MenuItemRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UpdateMenuItemUseCaseTest")
class UpdateMenuItemUseCaseTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @InjectMocks
    private UpdateMenuItemUseCase updateMenuItemUseCase;

    @Test
    @DisplayName("Should update and return menu item when it exists")
    void shouldUpdateMenuItemWhenExists() {
        Long id = 1L;
        MenuItemRequest request = new MenuItemRequest(
                "New Name",
                "New Desc",
                new BigDecimal("10.99"),
                true,
                "photo.jpg"
        );
        MenuItem existingItem = MenuItem.builder().id(id).build();

        when(menuItemRepository.findById(id)).thenReturn(Optional.of(existingItem));
        when(menuItemRepository.save(any(MenuItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<MenuItem> result = updateMenuItemUseCase.execute(id, request);

        assertTrue(result.isPresent());
        assertEquals("New Name", result.get().getName());
        assertEquals(new BigDecimal("10.99"), result.get().getPrice());
        verify(menuItemRepository).save(any(MenuItem.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when item does not exist")
    void shouldThrowExceptionWhenItemNotFound() {
        Long id = 1L;
        MenuItemRequest request = new MenuItemRequest(
                "Name",
                "Desc",
                BigDecimal.TEN,
                false,
                "img.png"
        );

        when(menuItemRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            updateMenuItemUseCase.execute(id, request);
        });

        verify(menuItemRepository, never()).save(any());
    }
}

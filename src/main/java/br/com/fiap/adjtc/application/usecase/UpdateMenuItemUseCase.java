package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.MenuItem;
import br.com.fiap.adjtc.domain.repository.MenuItemRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.MenuItemRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class UpdateMenuItemUseCase {
    private final MenuItemRepository menuItemRepository;

    public UpdateMenuItemUseCase(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    public Optional<MenuItem> execute(Long id, MenuItemRequest request) {
        menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + id));
        var updatedMenuItem =
                MenuItem.builder()
                        .id(id)
                        .name(request.name())
                        .description(request.description())
                        .price(request.price())
                        .availableInRestaurantOnly(request.availableInRestaurantOnly())
                        .photo(request.photo())
                        .build();
        return Optional.of(menuItemRepository.save(updatedMenuItem));
    }
}

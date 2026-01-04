package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.model.MenuItem;
import br.com.fiap.adjtc.domain.repository.MenuItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GetMenuItemsUseCase {
    private final MenuItemRepository menuItemRepository;

    public GetMenuItemsUseCase(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    public Page<MenuItem> execute(Pageable pageable) {
        return menuItemRepository.findAll(pageable);
    }
}

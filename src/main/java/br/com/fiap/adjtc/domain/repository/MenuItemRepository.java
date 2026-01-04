package br.com.fiap.adjtc.domain.repository;

import br.com.fiap.adjtc.domain.model.MenuItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface MenuItemRepository {
    MenuItem save(MenuItem menuItem);
    Optional<MenuItem> findById(Long id);
    Page<MenuItem> findAll(Pageable pageable);
    void deleteById(Long id);
}

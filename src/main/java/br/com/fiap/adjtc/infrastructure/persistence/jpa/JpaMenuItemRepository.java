package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.domain.model.MenuItem;
import br.com.fiap.adjtc.domain.repository.MenuItemRepository;
import br.com.fiap.adjtc.infrastructure.mapper.MenuItemMapper;
import br.com.fiap.adjtc.infrastructure.persistence.entity.MenuItemEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaMenuItemRepository implements MenuItemRepository {
    private final SpringDataMenuItemRepository repository;
    private final MenuItemMapper mapper;

    public JpaMenuItemRepository(SpringDataMenuItemRepository repository, MenuItemMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public MenuItem save(MenuItem menuItem) {
        MenuItemEntity entity = mapper.toEntity(menuItem);
        MenuItemEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<MenuItem> findById(Long id) {
        Optional<MenuItemEntity> entity = repository.findById(id);
        return entity.map(mapper::toDomain);
    }

    @Override
    public Page<MenuItem> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        Optional<MenuItemEntity> entity = repository.findById(id);
        entity.ifPresent((e) -> repository.deleteById(id));
    }
}

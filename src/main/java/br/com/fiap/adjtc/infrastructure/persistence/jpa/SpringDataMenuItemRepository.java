package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.infrastructure.persistence.entity.MenuItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataMenuItemRepository extends JpaRepository<MenuItemEntity, Long> {
}

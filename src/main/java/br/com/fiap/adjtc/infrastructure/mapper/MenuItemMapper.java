package br.com.fiap.adjtc.infrastructure.mapper;

import br.com.fiap.adjtc.domain.model.MenuItem;
import br.com.fiap.adjtc.infrastructure.persistence.entity.MenuItemEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class MenuItemMapper {

    public MenuItem toDomain(MenuItemEntity entity) {
        if (entity == null) {
            return null;
        }

        return MenuItem.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .price(entity.getPrice())
                .availableInRestaurantOnly(entity.isAvailableInRestaurantOnly())
                .photo(entity.getPhoto())
                .build();
    }

    public MenuItemEntity toEntity(MenuItem domain) {
        if (domain == null) {
            return null;
        }

        return MenuItemEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .description(domain.getDescription())
                .price(domain.getPrice())
                .availableInRestaurantOnly(domain.isAvailableInRestaurantOnly())
                .photo(domain.getPhoto())
                .build();
    }

    public List<MenuItem> toDomainList(List<MenuItemEntity> entityList) {
        if (entityList == null) {
            return null;
        }
        return entityList.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }
}

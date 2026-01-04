package br.com.fiap.adjtc.infrastructure.mapper;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.infrastructure.persistence.entity.RestaurantEntity;
import br.com.fiap.adjtc.infrastructure.persistence.jpa.SpringDataUserRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RestaurantMapper {
    private final SpringDataUserRepository springDataUserRepository;
    private final UserMapper userMapper;

    public RestaurantMapper(SpringDataUserRepository springDataUserRepository, UserMapper userMapper) {
        this.springDataUserRepository = springDataUserRepository;
        this.userMapper = userMapper;
    }

    public Restaurant toDomain(RestaurantEntity entity) {
        if (entity == null) {
            return null;
        }

        var ownerId = entity.getOwner().getId();
        var user = springDataUserRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + ownerId));

        return Restaurant.builder()
                .id(entity.getId())
                .name(entity.getName())
                .address(entity.getAddress())
                .cuisineType(entity.getCuisineType())
                .openingHours(entity.getOpeningHours())
                .owner(userMapper.toDomain(user))
                .build();
    }

    public RestaurantEntity toEntity(Restaurant domain) {
        if (domain == null) {
            return null;
        }

        var ownerId = domain.getOwner().getId();
        var user = springDataUserRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + ownerId));

        return RestaurantEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .address(domain.getAddress())
                .cuisineType(domain.getCuisineType())
                .openingHours(domain.getOpeningHours())
                .owner(user)
                .build();
    }

    public List<Restaurant> toDomainList(List<RestaurantEntity> entityList) {
        if (entityList == null) {
            return null;
        }
        return entityList.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }
}

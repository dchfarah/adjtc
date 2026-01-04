package br.com.fiap.adjtc.infrastructure.mapper;

import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.infrastructure.persistence.entity.UserTypeEntity;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserTypeMapper {

    public UserType toDomain(UserTypeEntity entity) {
        if (entity == null) {
            return null;
        }

        return UserType.builder()
                .id(entity.getId())
                .name(entity.getName())
                .build();
    }

    public UserTypeEntity toEntity(UserType domain) {
        if (domain == null) {
            return null;
        }

        return UserTypeEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .build();
    }

    public List<UserType> toDomainList(List<UserTypeEntity> entityList) {
        if (entityList == null) {
            return Collections.emptyList();
        }
        return entityList.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }
}

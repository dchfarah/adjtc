package br.com.fiap.adjtc.infrastructure.mapper;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.infrastructure.persistence.entity.UserEntity;
import br.com.fiap.adjtc.infrastructure.persistence.jpa.SpringDataUserTypeRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserMapper {
    private final SpringDataUserTypeRepository springDataUserTypeRepository;
    private final UserTypeMapper userTypeMapper;

    public UserMapper(SpringDataUserTypeRepository springDataUserTypeRepository, UserTypeMapper userTypeMapper) {
        this.springDataUserTypeRepository = springDataUserTypeRepository;
        this.userTypeMapper = userTypeMapper;
    }

    public User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }

        return User.builder()
                .id(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .login(entity.getLogin())
                .password(entity.getPassword())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .address(entity.getAddress())
                .userType(userTypeMapper.toDomain(entity.getUserTypeEntity()))
                .build();
    }

    public UserEntity toEntity(User domain) {
        if (domain == null) {
            return null;
        }

        var userTypeName = domain.getUserType().getName();
        var userTypeEntity = springDataUserTypeRepository.findByName(userTypeName)
                .orElseThrow(() -> new ResourceNotFoundException("User type not found: " + userTypeName));

        return UserEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .email(domain.getEmail())
                .login(domain.getLogin())
                .password(domain.getPassword())
                .address(domain.getAddress())
                .userTypeEntity(userTypeEntity)
                .build();
    }

    public List<User> toDomainList(List<UserEntity> entityList) {
        if (entityList == null) {
            return null;
        }
        return entityList.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }
}

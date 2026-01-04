package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import br.com.fiap.adjtc.infrastructure.mapper.UserTypeMapper;
import br.com.fiap.adjtc.infrastructure.persistence.entity.UserTypeEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaUserTypeRepository implements UserTypeRepository {
    private final SpringDataUserTypeRepository repository;
    private final UserTypeMapper mapper;

    public JpaUserTypeRepository(SpringDataUserTypeRepository repository, UserTypeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public UserType save(UserType userType) {
        UserTypeEntity entity = mapper.toEntity(userType);
        UserTypeEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<UserType> findById(Long id) {
        Optional<UserTypeEntity> entity = repository.findById(id);
        return entity.map(mapper::toDomain);
    }

    @Override
    public Optional<UserType> findByName(String name) {
        Optional<UserTypeEntity> entity = repository.findByName(name);
        return entity.map(mapper::toDomain);
    }

    @Override
    public List<UserType> findAll() {
        List<UserTypeEntity> entityList = repository.findAll();
        return mapper.toDomainList(entityList);
    }

    @Override
    public void deleteById(Long id) {
        Optional<UserTypeEntity> entity = repository.findById(id);
        entity.ifPresent((e) -> repository.deleteById(id));
    }
}

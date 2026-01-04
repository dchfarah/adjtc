package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.infrastructure.mapper.UserMapper;
import br.com.fiap.adjtc.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaUserRepository implements UserRepository {
    private final SpringDataUserRepository repository;
    private final UserMapper mapper;

    public JpaUserRepository(SpringDataUserRepository repository, UserMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public User save(User user) {
        UserEntity entity = mapper.toEntity(user);
        UserEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<User> findById(Long id) {
        Optional<UserEntity> entity = repository.findById(id);
        return entity.map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        Optional<UserEntity> entity = repository.findByLogin(login);
        return entity.map(mapper::toDomain);
    }

    @Override
    public List<User> findByName(String name) {
        List<UserEntity> entityList = repository.findByNameContainingIgnoreCase(name);
        return mapper.toDomainList(entityList);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public boolean existsByLogin(String login) {
        return repository.existsByLogin(login);
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        Optional<UserEntity> entity = repository.findById(id);
        entity.ifPresent((e) -> repository.deleteById(id));
    }
}

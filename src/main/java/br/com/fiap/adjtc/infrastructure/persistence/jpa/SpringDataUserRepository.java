package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataUserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByLogin(String login);
    List<UserEntity> findByNameContainingIgnoreCase(String name);
    boolean existsByEmail(String email);
    boolean existsByLogin(String login);
}

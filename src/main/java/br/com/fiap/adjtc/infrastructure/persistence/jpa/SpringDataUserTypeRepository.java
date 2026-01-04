package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.infrastructure.persistence.entity.UserTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataUserTypeRepository extends JpaRepository<UserTypeEntity, Long> {
    Optional<UserTypeEntity> findByName(String name);
}

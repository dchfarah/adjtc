package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.infrastructure.persistence.entity.RestaurantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataRestaurantRepository extends JpaRepository<RestaurantEntity, Long> {
}

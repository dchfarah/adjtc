package br.com.fiap.adjtc.domain.repository;

import br.com.fiap.adjtc.domain.model.Restaurant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface RestaurantRepository {
    Restaurant save(Restaurant restaurant);
    Optional<Restaurant> findById(Long id);
    Page<Restaurant> findAll(Pageable pageable);
    void deleteById(Long id);
}

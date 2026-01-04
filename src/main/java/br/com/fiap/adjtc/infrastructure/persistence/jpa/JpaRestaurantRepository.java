package br.com.fiap.adjtc.infrastructure.persistence.jpa;

import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.domain.repository.RestaurantRepository;
import br.com.fiap.adjtc.infrastructure.mapper.RestaurantMapper;
import br.com.fiap.adjtc.infrastructure.persistence.entity.RestaurantEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaRestaurantRepository implements RestaurantRepository {
    private final SpringDataRestaurantRepository repository;
    private final RestaurantMapper mapper;

    public JpaRestaurantRepository(SpringDataRestaurantRepository repository, RestaurantMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Restaurant save(Restaurant restaurant) {
        RestaurantEntity entity = mapper.toEntity(restaurant);
        RestaurantEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Restaurant> findById(Long id) {
        Optional<RestaurantEntity> entity = repository.findById(id);
        return entity.map(mapper::toDomain);
    }

    @Override
    public Page<Restaurant> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        Optional<RestaurantEntity> entity = repository.findById(id);
        entity.ifPresent((e) -> repository.deleteById(id));
    }
}

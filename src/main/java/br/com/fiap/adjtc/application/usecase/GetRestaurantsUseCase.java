package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.domain.repository.RestaurantRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GetRestaurantsUseCase {
    private final RestaurantRepository restaurantRepository;

    public GetRestaurantsUseCase(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    public Page<Restaurant> execute(Pageable pageable) {
        return restaurantRepository.findAll(pageable);
    }
}

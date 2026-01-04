package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.OwnerRequiredException;
import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.domain.repository.RestaurantRepository;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.RestaurantRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class UpdateRestaurantUseCase {
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public UpdateRestaurantUseCase(RestaurantRepository restaurantRepository, UserRepository userRepository) {
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    public Optional<Restaurant> execute(Long id, RestaurantRequest request) {
        restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found: " + id));
        var ownerId = request.ownerId();
        var existingUser = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + ownerId));
        if (!existingUser.getUserType().getName().equals("OWNER")) {
            throw new OwnerRequiredException(String.format("The provided user (%s) is not of type OWNER ", ownerId));
        }
        var updatedRestaurant =
                Restaurant.builder()
                        .id(id)
                        .name(request.name())
                        .address(request.address())
                        .cuisineType(request.cuisineType())
                        .openingHours(request.openingHours())
                        .owner(existingUser)
                        .build();
        return Optional.of(restaurantRepository.save(updatedRestaurant));
    }
}

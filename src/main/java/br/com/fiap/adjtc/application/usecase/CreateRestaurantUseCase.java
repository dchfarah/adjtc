package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.OwnerRequiredException;
import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.Restaurant;
import br.com.fiap.adjtc.domain.repository.RestaurantRepository;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.RestaurantRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CreateRestaurantUseCase {
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public CreateRestaurantUseCase(RestaurantRepository restaurantRepository, UserRepository userRepository) {
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    public Restaurant execute(RestaurantRequest request) {
        var ownerId = request.ownerId();
        var existingUser = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + ownerId));
        if (!existingUser.getUserType().getName().equals("OWNER")) {
            throw new OwnerRequiredException(String.format("The provided user (%s) is not of type OWNER ", ownerId));
        }
        var newRestaurant =
                Restaurant.builder()
                        .name(request.name())
                        .address(request.address())
                        .cuisineType(request.cuisineType())
                        .openingHours(request.openingHours())
                        .owner(existingUser)
                        .build();
        return restaurantRepository.save(newRestaurant);
    }
}

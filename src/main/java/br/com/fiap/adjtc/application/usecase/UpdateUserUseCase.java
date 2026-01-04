package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.UserUpdateRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class UpdateUserUseCase {
    private final UserRepository userRepository;
    private final UserTypeRepository userTypeRepository;

    public UpdateUserUseCase(UserRepository userRepository, UserTypeRepository userTypeRepository) {
        this.userRepository = userRepository;
        this.userTypeRepository = userTypeRepository;
    }

    public Optional<User> execute(Long id, UserUpdateRequest request) {
        var existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        var userType = userTypeRepository.findByName(request.userType())
                .orElseThrow(() -> new ResourceNotFoundException("User type not found: " + request.userType()));
        var updatedUser =
                User.builder()
                        .id(id)
                        .name(request.name())
                        .email(existingUser.getEmail())
                        .login(existingUser.getLogin())
                        .password(existingUser.getPassword())
                        .address(request.address())
                        .userType(userType)
                        .build();
        return Optional.of(userRepository.save(updatedUser));
    }
}

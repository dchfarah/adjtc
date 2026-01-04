package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.EmailAlreadyInUseException;
import br.com.fiap.adjtc.application.usecase.exceptions.LoginAlreadyInUseException;
import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.UserRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CreateUserUseCase {
    private final UserRepository userRepository;
    private final UserTypeRepository userTypeRepository;
    private final PasswordEncoder passwordEncoder;

    public CreateUserUseCase(
            UserRepository userRepository,
            UserTypeRepository userTypeRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userTypeRepository = userTypeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User execute(UserRequest request) {
        String email = request.email();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyInUseException("Email (" + email + ") is already in use");
        }
        String login = request.login();
        if (userRepository.existsByLogin(login)) {
            throw new LoginAlreadyInUseException("Login (" + login + ") is already in use");
        }
        var userType = userTypeRepository.findByName(request.userType())
                .orElseThrow(() -> new ResourceNotFoundException("User type not found: " + request.userType()));
        var newUser =
                User.builder()
                        .name(request.name())
                        .email(email)
                        .login(login)
                        .password(passwordEncoder.encode(request.password()))
                        .address(request.address())
                        .userType(userType)
                        .build();
        return userRepository.save(newUser);
    }
}

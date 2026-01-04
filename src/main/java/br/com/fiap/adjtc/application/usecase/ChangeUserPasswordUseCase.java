package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.InvalidCredentialsException;
import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.UserChangePasswordRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ChangeUserPasswordUseCase {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ChangeUserPasswordUseCase(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void execute(UserChangePasswordRequest request) {
        userRepository.findByLogin(request.login()).ifPresentOrElse(
                user -> {
                    String currentPassword = request.currentPassword();
                    String newPassword = request.newPassword();
                    if (passwordEncoder.matches(currentPassword, user.getPassword())) {
                        user.setPassword(passwordEncoder.encode(newPassword));
                        userRepository.save(user);
                    } else {
                        throw new InvalidCredentialsException("Incorrect credentials");
                    }
                },
                () -> {
                    throw new ResourceNotFoundException("User not found: " + request.login());
                }
        );
    }
}

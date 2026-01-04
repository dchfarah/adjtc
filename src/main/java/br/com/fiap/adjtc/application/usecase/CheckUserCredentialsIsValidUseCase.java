package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.UserCredentialsRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CheckUserCredentialsIsValidUseCase {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CheckUserCredentialsIsValidUseCase(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean execute(UserCredentialsRequest request) {
        return userRepository.findByLogin(request.login())
                .filter(user -> passwordEncoder.matches(request.password(), user.getPassword()))
                .isPresent();
    }
}

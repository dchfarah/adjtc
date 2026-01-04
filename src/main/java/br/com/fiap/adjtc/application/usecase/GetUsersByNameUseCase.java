package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class GetUsersByNameUseCase {
    private final UserRepository userRepository;

    public GetUsersByNameUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> execute(String name) {
        return userRepository.findByName(name);
    }
}

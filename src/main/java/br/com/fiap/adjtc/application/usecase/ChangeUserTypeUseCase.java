package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import br.com.fiap.adjtc.infrastructure.web.dto.UserChangeUserTypeRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ChangeUserTypeUseCase {
    private final UserRepository userRepository;
    private final UserTypeRepository userTypeRepository;

    public ChangeUserTypeUseCase(UserRepository userRepository, UserTypeRepository userTypeRepository) {
        this.userRepository = userRepository;
        this.userTypeRepository = userTypeRepository;
    }

    public void execute(UserChangeUserTypeRequest request) {
        var login = request.login();
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + login));
        if (user.getUserType().getName().equals(request.userTypeName())) { return; }

        var userTypeName = request.userTypeName();
        UserType userType = userTypeRepository.findByName(userTypeName)
                .orElseThrow(() -> new ResourceNotFoundException("User type not found: " + userTypeName));
        user.setUserType(userType);
        userRepository.save(user);
    }
}

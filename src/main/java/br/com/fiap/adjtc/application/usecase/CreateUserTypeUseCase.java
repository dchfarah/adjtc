package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.UserTypeNameAlreadyExistsException;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class CreateUserTypeUseCase {
    private final UserTypeRepository userTypeRepository;

    public CreateUserTypeUseCase(UserTypeRepository userTypeRepository) {
        this.userTypeRepository = userTypeRepository;
    }

    public UserType execute(UserType userType) {
        Optional<UserType> existingUserType = userTypeRepository.findByName(userType.getName());
        if (existingUserType.isPresent()) {
            throw new UserTypeNameAlreadyExistsException(
                    "User type name (" + userType.getName() + ") is already registered");
        }
        return userTypeRepository.save(userType);
    }
}

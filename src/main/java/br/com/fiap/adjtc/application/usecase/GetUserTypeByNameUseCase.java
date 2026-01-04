package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GetUserTypeByNameUseCase {
    private final UserTypeRepository userTypeRepository;

    public GetUserTypeByNameUseCase(UserTypeRepository userTypeRepository) {
        this.userTypeRepository = userTypeRepository;
    }

    public UserType execute(String name) {
        return userTypeRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("User type not found: " + name));
    }
}

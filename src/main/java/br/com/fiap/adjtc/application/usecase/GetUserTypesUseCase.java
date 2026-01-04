package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class GetUserTypesUseCase {
    private final UserTypeRepository userTypeRepository;

    public GetUserTypesUseCase(UserTypeRepository userTypeRepository) {
        this.userTypeRepository = userTypeRepository;
    }

    public List<UserType> execute() {
        return userTypeRepository.findAll();
    }
}

package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import br.com.fiap.adjtc.infrastructure.mapper.UserTypeMapper;
import br.com.fiap.adjtc.infrastructure.web.dto.UserTypeRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class UpdateUserTypeUseCase {
    private final UserTypeRepository userTypeRepository;

    public UpdateUserTypeUseCase(UserTypeRepository userTypeRepository, UserTypeMapper userTypeMapper) {
        this.userTypeRepository = userTypeRepository;
    }

    public Optional<UserType> execute(Long id, UserTypeRequest request) {
        userTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User type not found: " + id));
        var updatedUserType = UserType.builder().id(id).name(request.name()).build();
        return Optional.of(userTypeRepository.save(updatedUserType));
    }
}

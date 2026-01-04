package br.com.fiap.adjtc.application.usecase;

import br.com.fiap.adjtc.application.usecase.exceptions.ResourceNotFoundException;
import br.com.fiap.adjtc.domain.repository.UserTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeleteUserTypeByIdUseCase {
        private final UserTypeRepository userTypeRepository;

        public DeleteUserTypeByIdUseCase(UserTypeRepository userTypeRepository) {
            this.userTypeRepository = userTypeRepository;
        }

        public void execute(Long id) {
            userTypeRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User type not found: " + id));
            userTypeRepository.deleteById(id);
        }
}

package br.com.fiap.adjtc.domain.repository;

import br.com.fiap.adjtc.domain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(Long id);
    Optional<User> findByLogin(String login);
    List<User> findByName(String name);
    boolean existsByEmail(String email);
    boolean existsByLogin(String login);
    Page<User> findAll(Pageable pageable);
    void deleteById(Long id);
}

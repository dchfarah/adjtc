package br.com.fiap.adjtc.repositories;

import br.com.fiap.adjtc.entities.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    List<User> findAll(int size, int offset);
    Optional<User> findById(Long id);
    List<User> findByName(String name);
    Optional<User> findByLogin(String login);
    boolean existsByEmail(String email);
    int save(User user);
    int update(User user, Long id);
    int delete(Long id);
}

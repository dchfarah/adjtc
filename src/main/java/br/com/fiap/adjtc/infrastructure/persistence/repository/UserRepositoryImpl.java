package br.com.fiap.adjtc.infrastructure.persistence.repository;

import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {
    private final JdbcClient jdbcClient;

    public UserRepositoryImpl(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<User> findAll(int size, int offset) {
        return jdbcClient
                .sql("SELECT * FROM users LIMIT :size OFFSET :offset")
                .param("size", size)
                .param("offset", offset)
                .query(User.class)
                .list();
    }

    @Override
    public Optional<User> findById(Long id) {
        return jdbcClient
                .sql("SELECT * FROM users WHERE id = :id")
                .param("id", id)
                .query(User.class)
                .optional();
    }

    @Override
    public List<User> findByName(String name) {
        return jdbcClient
                .sql("SELECT * FROM users WHERE LOWER(name) LIKE LOWER(:name)")
                .param("name", "%" + name.trim().toLowerCase() + "%")
                .query(User.class)
                .list();
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return jdbcClient
                .sql("SELECT * FROM users WHERE login = :login")
                .param("login", login)
                .query(User.class)
                .optional();
    }

    @Override
    public boolean existsByEmail(String email) {
        var count = jdbcClient
                .sql("SELECT COUNT(*) FROM users WHERE email = :email")
                .param("email", email)
                .query(int.class)
                .single();

        return count > 0;
    }

    @Override
    public int save(User user) {
        String sql = """
                INSERT INTO users
                  (name, email, login, password, last_modification_date, address, user_role)
                VALUES
                  (:name, :email, :login, :password, :last_modification_date, :address, :user_role)
                """;

        return jdbcClient
                .sql(sql)
                .param("name", user.getName())
                .param("email", user.getEmail())
                .param("login", user.getLogin())
                .param("password", user.getPassword())
                .param("last_modification_date", LocalDate.now())
                .param("address", user.getAddress())
                .param("user_role", user.getUserRole().name())
                .update();
    }

    @Override
    public int update(User user, Long id) {
        String sql = """
                UPDATE users
                SET
                  name = :name,
                  email = :email,
                  login = :login,
                  password = :password,
                  last_modification_date = :last_modification_date,
                  address = :address,
                  user_role = :user_role
                WHERE id = :id
                """;

        return jdbcClient
                .sql(sql)
                .param("name", user.getName())
                .param("email", user.getEmail())
                .param("login", user.getLogin())
                .param("password", user.getPassword())
                .param("last_modification_date", LocalDate.now())
                .param("address", user.getAddress())
                .param("user_role", user.getUserRole().name())
                .param("id", id)
                .update();
    }

    @Override
    public int delete(Long id) {
        return jdbcClient
                .sql("DELETE FROM users WHERE id = :id")
                .param("id", id)
                .update();
    }
}

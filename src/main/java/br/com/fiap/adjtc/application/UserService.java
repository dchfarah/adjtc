package br.com.fiap.adjtc.application;

import br.com.fiap.adjtc.infrastructure.web.dto.UserChangePasswordRequestDTO;
import br.com.fiap.adjtc.infrastructure.web.dto.UserCredentialsRequestDTO;
import br.com.fiap.adjtc.infrastructure.web.dto.UserRequestDTO;
import br.com.fiap.adjtc.infrastructure.web.dto.UserUpdateRequestDTO;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.repository.UserRepository;
import br.com.fiap.adjtc.application.exceptions.EmailAlreadyInUseException;
import br.com.fiap.adjtc.application.exceptions.EntitySaveException;
import br.com.fiap.adjtc.application.exceptions.InvalidCredentialsException;
import br.com.fiap.adjtc.application.exceptions.ResourceNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> findAllUsers(int page, int size) {
        int offset = (page - 1) * size;
        return userRepository.findAll(size, offset);
    }

    public List<User> findUsersByName(String name) {
        return userRepository.findByName(name);
    }

    public Optional<User> findUserByLogin(String login) {
        return userRepository.findByLogin(login);
    }

    public void saveUser(UserRequestDTO userRequestDTO) {
        String email = userRequestDTO.email();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyInUseException("Email (" + email + ") is already in use");
        }

        var user = User.builder()
                .name(userRequestDTO.name())
                .email(email)
                .login(userRequestDTO.login())
                .password(encodePassword(userRequestDTO.password()))
                .address(userRequestDTO.address())
                .userRole(userRequestDTO.userRole())
                .build();

        int rowsInserted = userRepository.save(user);
        if (rowsInserted == 0) {
            throw new EntitySaveException("Error saving user " + user.getLogin());
        }
    }

    public void updateUser(UserUpdateRequestDTO userUpdateRequestDTO, Long id) {
        userRepository.findById(id).ifPresentOrElse(
                u -> {
                    var user = User
                            .builder()
                            .name(userUpdateRequestDTO.name())
                            .email(u.getEmail())
                            .login(u.getLogin())
                            .password(u.getPassword())
                            .address(userUpdateRequestDTO.address())
                            .userRole(userUpdateRequestDTO.userRole())
                            .build();

                    userRepository.update(user, id);
                },
                () -> {
                    throw new ResourceNotFoundException("User not found");
                }
        );

    }

    public void deleteUser(Long id) {
        int rowsDeleted = userRepository.delete(id);
        if (rowsDeleted == 0) {
            throw new ResourceNotFoundException("User not found");
        }
    }

    public void changeUserPassword(UserChangePasswordRequestDTO userChangePasswordRequestDTO) {
        findUserByLogin(userChangePasswordRequestDTO.login()).ifPresentOrElse(
                u -> {
                    String currentPassword = userChangePasswordRequestDTO.currentPassword();
                    String newPassword = userChangePasswordRequestDTO.newPassword();
                    if (passwordEncoder.matches(currentPassword, u.getPassword())) {
                        u.setPassword(encodePassword(newPassword));
                        userRepository.update(u, u.getId());
                    } else {
                        throw new InvalidCredentialsException("Incorrect credentials");
                    }
                },
                () -> {
                    throw new ResourceNotFoundException("User not found");
                }
        );
    }

    public boolean hasValidCredentials(UserCredentialsRequestDTO userCredentialsRequestDTO) {
        return findUserByLogin(userCredentialsRequestDTO.login())
                .filter(u -> passwordEncoder.matches(userCredentialsRequestDTO.password(), u.getPassword()))
                .isPresent();
    }

    private String encodePassword(String plainTextPassword) {
        return passwordEncoder.encode(plainTextPassword);
    }
}

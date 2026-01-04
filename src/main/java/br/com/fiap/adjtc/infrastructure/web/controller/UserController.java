package br.com.fiap.adjtc.infrastructure.web.controller;

import br.com.fiap.adjtc.application.usecase.*;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.infrastructure.web.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User", description = "User CRUD operations, credential validation, email and login uniqueness check")
public class UserController {
    private final ChangeUserPasswordUseCase changeUserPasswordUseCase;
    private final ChangeUserTypeUseCase changeUserTypeUseCase;
    private final CheckUserCredentialsIsValidUseCase checkUserCredentialsIsValidUseCase;
    private final CreateUserUseCase createUserUseCase;
    private final DeleteUserByIdUseCase deleteUserByIdUseCase;
    private final GetUserByLoginUseCase getUserByLoginUseCase;
    private final GetUsersByNameUseCase getUsersByNameUseCase;
    private final GetUsersUseCase getUsersUseCase;
    private final UpdateUserUseCase updateUserUseCase;

    public UserController(
            ChangeUserPasswordUseCase changeUserPasswordUseCase,
            ChangeUserTypeUseCase changeUserTypeUseCase,
            CheckUserCredentialsIsValidUseCase checkUserCredentialsIsValidUseCase,
            CreateUserUseCase createUserUseCase,
            DeleteUserByIdUseCase deleteUserByIdUseCase,
            GetUserByLoginUseCase getUserByLoginUseCase,
            GetUsersByNameUseCase getUsersByNameUseCase,
            GetUsersUseCase getUsersUseCase,
            UpdateUserUseCase updateUserUseCase
    ) {
        this.changeUserPasswordUseCase = changeUserPasswordUseCase;
        this.changeUserTypeUseCase = changeUserTypeUseCase;
        this.checkUserCredentialsIsValidUseCase = checkUserCredentialsIsValidUseCase;
        this.createUserUseCase = createUserUseCase;
        this.deleteUserByIdUseCase = deleteUserByIdUseCase;
        this.getUserByLoginUseCase = getUserByLoginUseCase;
        this.getUsersByNameUseCase = getUsersByNameUseCase;
        this.getUsersUseCase = getUsersUseCase;
        this.updateUserUseCase = updateUserUseCase;
    }

    @PutMapping("/change-password")
    @Tag(name = "User", description = "Change the user's PASSWORD")
    @Operation(
            summary = "Change user's password",
            description = "Updates the password for the user identified by their credentials."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User password updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "401", description = "Invalid current password")
    })
    public ResponseEntity<Void> updatePassword(@Valid @RequestBody UserChangePasswordRequest request) {
        changeUserPasswordUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
    }

    @PutMapping("/change-user-type")
    @Tag(name = "User", description = "Change the user's user type")
    @Operation(
            summary = "Change user's user type",
            description = "Updates the user type for the user identified by their login."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User type updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User type/User not found")
    })
    public ResponseEntity<Void> updateUserType(@Valid @RequestBody UserChangeUserTypeRequest request) {
        changeUserTypeUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
    }

    @PostMapping("/validate-credentials")
    @Tag(name = "User", description = "Validate user credentials")
    @Operation(
            summary = "Validate user credentials",
            description = "Checks if the provided credentials are valid, returning appropriate response."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid login or password"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<String> validateCredentials(@Valid @RequestBody UserCredentialsRequest request) {
        boolean isValid = checkUserCredentialsIsValidUseCase.execute(request);

        if (isValid) {
            return ResponseEntity.ok("Valid credentials");
        } else {
            return ResponseEntity.status(401).body("Invalid login or password");
        }
    }

    @PostMapping
    @Tag(name = "User", description = "Save a new user")
    @Operation(
            summary = "Registers a new user",
            description = "Creates a new user using provided information. Email must be unique."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Email already in use"),
            @ApiResponse(responseCode = "500", description = "Error saving entity")
    })
    public ResponseEntity<Void> create(@Valid @RequestBody UserRequest request) {
        createUserUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED.value()).build();
    }

    @DeleteMapping("/{id}")
    @Tag(name = "User", description = "Delete a user by ID")
    @Operation(
            summary = "Delete a user",
            description = "Removes the user identified by the specified ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        deleteUserByIdUseCase.execute(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
    }

    @GetMapping(params = "login")
    @Tag(name = "User", description = "Retrieve user by LOGIN")
    @Operation(
            summary = "User search by LOGIN",
            description = "Search user by LOGIN."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Find user whose LOGIN matches the provided one."
            )
    })
    public ResponseEntity<User> findByLogin(@RequestParam String login) {
        var userFound = getUserByLoginUseCase.execute(login);
        return ResponseEntity.ok(userFound);
    }

    @GetMapping(params = "name")
    @Tag(name = "User", description = "Retrieve users by NAME")
    @Operation(
            summary = "Users search by NAME",
            description = "Search users by NAME."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Find users whose NAME matches the provided search term."
            )
    })
    public ResponseEntity<List<User>> findByName(@RequestParam String name) {
        var users = getUsersByNameUseCase.execute(name);
        return ResponseEntity.ok(users);
    }

    @GetMapping
    @Tag(name = "User", description = "Retrieve all users")
    @Operation(
            summary = "Retrieve users with pagination",
            description = "Searches all users with pagination parameters."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ok")
    })
    public ResponseEntity<Page<User>> findAll(
            @RequestParam(name = "page", required = true, defaultValue = "0") int page,
            @RequestParam(name = "size", required = true, defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(getUsersUseCase.execute(pageable));
    }

    @PutMapping("/{id}")
    @Tag(name = "User", description = "Update user fields")
    @Operation(
            summary = "Update user fields including NAME, ADDRESS and TYPE",
            description = "Updates specified fields of the user identified by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User fields updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<Void> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        updateUserUseCase.execute(id, request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
    }
}

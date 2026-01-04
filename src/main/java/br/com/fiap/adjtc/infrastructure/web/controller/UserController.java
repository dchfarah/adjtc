package br.com.fiap.adjtc.infrastructure.web.controller;

import br.com.fiap.adjtc.infrastructure.web.dto.UserChangePasswordRequestDTO;
import br.com.fiap.adjtc.infrastructure.web.dto.UserCredentialsRequestDTO;
import br.com.fiap.adjtc.infrastructure.web.dto.UserRequestDTO;
import br.com.fiap.adjtc.infrastructure.web.dto.UserUpdateRequestDTO;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.application.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User", description = "User CRUD operations, credential validation, and email uniqueness check")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Tag(name = "User", description = "Retrieve all users")
    @Operation(
            summary = "Retrieve users with pagination",
            description = "Searchs all users with pagination parameters."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ok")
    })
    public ResponseEntity<List<User>> findAllUsers(
            @RequestParam("page") int page,
            @RequestParam("size") int size
    ) {
        var users = userService.findAllUsers(page, size);
        return ResponseEntity.ok(users);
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
    public ResponseEntity<List<User>> findUsersByName(@RequestParam String name) {
        var users = userService.findUsersByName(name);
        return ResponseEntity.ok(users);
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
    public ResponseEntity<String> validateUserCredentials(
            @Valid @RequestBody UserCredentialsRequestDTO userCredentialsRequestDTO
    ) {
        boolean isValid = userService.hasValidCredentials(userCredentialsRequestDTO);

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
    public ResponseEntity<Void> saveUser(@Valid @RequestBody UserRequestDTO userRequestDTO) {
        userService.saveUser(userRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED.value()).build();
    }

    @PutMapping("/{id}")
    @Tag(name = "User", description = "Update user fields")
    @Operation(
            summary = "Update user fields including NAME, ADDRESS, and ROLE",
            description = "Updates specified fields of the user identified by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User fields updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<Void> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequestDTO userUpdateRequestDTO
    ) {
        userService.updateUser(userUpdateRequestDTO, id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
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
    public ResponseEntity<Void> updateUserPassword(
            @Valid @RequestBody UserChangePasswordRequestDTO userChangePasswordRequestDTO
    ) {
        userService.changeUserPassword(userChangePasswordRequestDTO);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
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
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
    }
}

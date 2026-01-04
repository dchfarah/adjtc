package br.com.fiap.adjtc.infrastructure.web.controller;

import br.com.fiap.adjtc.application.usecase.*;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.infrastructure.web.dto.UserTypeRequest;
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
@RequestMapping("/api/v1/user-types")
public class UserTypeController {
    private final CreateUserTypeUseCase createUserTypeUseCase;
    private final DeleteUserTypeByIdUseCase deleteUserTypeByIDUseCase;
    private final GetUserTypeByIdUseCase getUserTypeByIdUseCase;
    private final GetUserTypeByNameUseCase getUserTypeByNameUseCase;
    private final GetUserTypesUseCase getUserTypesUseCase;
    private final UpdateUserTypeUseCase updateUserTypeUseCase;

    public UserTypeController(
            CreateUserTypeUseCase createUserTypeUseCase,
            DeleteUserTypeByIdUseCase deleteUserTypeByIDUseCase,
            GetUserTypeByIdUseCase getUserTypeByIdUseCase,
            GetUserTypeByNameUseCase getUserTypeByNameUseCase,
            GetUserTypesUseCase getUserTypesUseCase,
            UpdateUserTypeUseCase updateUserTypeUseCase
    ) {
        this.createUserTypeUseCase = createUserTypeUseCase;
        this.deleteUserTypeByIDUseCase = deleteUserTypeByIDUseCase;
        this.getUserTypeByIdUseCase = getUserTypeByIdUseCase;
        this.getUserTypeByNameUseCase = getUserTypeByNameUseCase;
        this.getUserTypesUseCase = getUserTypesUseCase;
        this.updateUserTypeUseCase = updateUserTypeUseCase;
    }

    @PostMapping
    @Tag(name = "UserType", description = "Save a new user type")
    @Operation(
            summary = "Registers a new user type",
            description = "Creates a new user type using provided information."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User type created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Name already in use"),
            @ApiResponse(responseCode = "500", description = "Error saving entity")
    })
    public ResponseEntity<Void> create(@Valid @RequestBody UserTypeRequest request) {
        var newUserType = UserType.builder().name(request.name()).build();
        createUserTypeUseCase.execute(newUserType);
        return ResponseEntity.status(HttpStatus.CREATED.value()).build();
    }

    @DeleteMapping("/{id}")
    @Tag(name = "UserType", description = "Delete an user type by ID")
    @Operation(
            summary = "Delete an user type",
            description = "Removes the user type identified by the specified ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User type deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User type not found")
    })
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        deleteUserTypeByIDUseCase.execute(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
    }

    @GetMapping("/id/{id}")
    @Tag(name = "UserType", description = "Retrieve user type by ID")
    @Operation(
            summary = "User type search by ID",
            description = "Search user type by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Find user type by provided ID."
            )
    })
    public ResponseEntity<UserType> findById(@PathVariable Long id){
        return ResponseEntity.ok(getUserTypeByIdUseCase.execute(id));
    }

    @GetMapping("/name/{name}")
    @Tag(name = "UserType", description = "Retrieve user type by NAME")
    @Operation(
            summary = "User type search by NAME",
            description = "Search user type by NAME."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Find user type by provided NAME."
            )
    })
    public ResponseEntity<UserType> findByName(@PathVariable String name){
        return ResponseEntity.ok(getUserTypeByNameUseCase.execute(name));
    }

    @GetMapping
    @Tag(name = "UserType", description = "Retrieve all user types")
    @Operation(
            summary = "Retrieve user types",
            description = "Searches all user types."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ok")
    })
    public ResponseEntity<List<UserType>> findAll(){
        return ResponseEntity.ok(getUserTypesUseCase.execute());
    }

    @PutMapping("/{id}")
    @Tag(name = "UserType", description = "Update user type field")
    @Operation(
            summary = "Update user type field NAME",
            description = "Updates specified field of the user type identified by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User field updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User type not found")
    })
    public ResponseEntity<Void> updateUserType(
            @PathVariable Long id,
            @Valid @RequestBody UserTypeRequest userTypeRequest
    ) {
        updateUserTypeUseCase.execute(id, userTypeRequest);
        return ResponseEntity.status(HttpStatus.NO_CONTENT.value()).build();
    }
}

package br.com.fiap.adjtc.infrastructure.web.controller;

import br.com.fiap.adjtc.application.usecase.*;
import br.com.fiap.adjtc.domain.model.User;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.infrastructure.web.dto.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@DisplayName("UserController")
class UserControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ChangeUserPasswordUseCase changeUserPasswordUseCase;

    @MockitoBean
    private ChangeUserTypeUseCase changeUserTypeUseCase;

    @MockitoBean
    private CheckUserCredentialsIsValidUseCase checkUserCredentialsIsValidUseCase;

    @MockitoBean
    private CreateUserUseCase createUserUseCase;

    @MockitoBean
    private DeleteUserByIdUseCase deleteUserByIdUseCase;

    @MockitoBean
    private GetUserByLoginUseCase getUserByLoginUseCase;

    @MockitoBean
    private GetUsersByNameUseCase getUsersByNameUseCase;

    @MockitoBean
    private GetUsersUseCase getUsersUseCase;

    @MockitoBean
    private UpdateUserUseCase updateUserUseCase;

    private String asJsonString(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Test
    @DisplayName("Should return CREATED when creating valid user")
    void shouldReturnCreatedWhenCreatingValidUser() throws Exception {
        UserRequest request = new UserRequest(
                "Doroteya Waind",
                "dwaind1@chicagotribune.com",
                "dwaind1",
                "password",
                "219 Fordem Alley",
                "CLIENT"
        );

        when(createUserUseCase.execute(any(UserRequest.class))).thenReturn(any(User.class));

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should return NO_CONTENT when deleting user by ID")
    void shouldReturnNoContentWhenDeletingExistingUser() throws Exception {
        Long userId = 1L;
        doNothing().when(deleteUserByIdUseCase).execute(userId);

        mockMvc.perform(delete("/api/v1/users/{id}", userId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return OK and user found by login")
    void shouldReturnOkAndUserWhenFindingByExistingLogin() throws Exception {
        String login = "dwaind1";
        UserType userType = UserType.builder().id(2L).name("CLIENT").build();
        User user = User.builder()
                .id(2L)
                .name("Doroteya Waind")
                .email("dwaind1@chicagotribune.com")
                .login(login)
                .password("password")
                .address("219 Fordem Alley")
                .userType(userType)
                .build();
        when(getUserByLoginUseCase.execute(login)).thenReturn(user);

        mockMvc.perform(get("/api/v1/users")
                        .param("login", login))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value(login))
                .andExpect(jsonPath("$.name").value("Doroteya Waind"));
    }

    @Test
    @DisplayName("Should return OK and all found users by name")
    void shouldReturnOkAndUserListWhenSearchingByName() throws Exception {
        String name = "John";
        UserType userType = UserType.builder().id(2L).name("CLIENT").build();
        User user = User.builder()
                .id(2L)
                .name("Doroteya Waind")
                .email("dwaind1@chicagotribune.com")
                .login("dwaind1")
                .password("password")
                .address("219 Fordem Alley")
                .userType(userType)
                .build();
        when(getUsersByNameUseCase.execute(name)).thenReturn(List.of(user));

        mockMvc.perform(get("/api/v1/users")
                        .param("name", name))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Doroteya Waind"))
                .andExpect(jsonPath("$[0].login").value("dwaind1"));
    }

    @Test
    @DisplayName("Should return OK and all found users paginated")
    void shouldReturnOkAndPagedUsersWhenListingAllWithPagination() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> page = new PageImpl<>(Collections.emptyList(), pageable, 0);
        when(getUsersUseCase.execute(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/users")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    @DisplayName("Should return NO_CONTENT when updating user by ID")
    void shouldReturnNoContentWhenUpdatingUserFieldsSuccessfully() throws Exception {
        Long userId = 1L;
        UserUpdateRequest request = new UserUpdateRequest(
                "New Name",
                "New Address",
                "CLIENT"
        );

        UserType userType = UserType.builder().id(1L).name("CLIENT").build();
        User updatedUser = User.builder()
                .id(1L)
                .name("DNew Name")
                .email("dwaind1@chicagotribune.com")
                .login("dwaind1")
                .password("password")
                .address("New Address")
                .userType(userType)
                .build();

        when(updateUserUseCase.execute(eq(userId), any(UserUpdateRequest.class)))
                .thenReturn(Optional.of(updatedUser));

        mockMvc.perform(put("/api/v1/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return NO_CONTENT when changing password by login")
    void shouldReturnNoContentWhenChangingPasswordSuccessfully() throws Exception {
        UserChangePasswordRequest request = new UserChangePasswordRequest(
                "dwaind1",
                "password",
                "new_password");

        doNothing().when(changeUserPasswordUseCase).execute(any(UserChangePasswordRequest.class));

        mockMvc.perform(put("/api/v1/users/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return NO_CONTENT when changing user's user type")
    void shouldReturnNoContentWhenChangingUserTypeSuccessfully() throws Exception {
        UserChangeUserTypeRequest request = new UserChangeUserTypeRequest(
                "dwaind1",
                "OWNER"
        );

        doNothing().when(changeUserTypeUseCase).execute(any(UserChangeUserTypeRequest.class));

        mockMvc.perform(put("/api/v1/users/change-user-type")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return OK and a successfull message on checking credentials")
    void shouldReturnOkAndValidMessageWhenCredentialsAreValid() throws Exception {
        UserCredentialsRequest request = new UserCredentialsRequest(
                "dwaind1",
                "password"
        );
        when(checkUserCredentialsIsValidUseCase.execute(any(UserCredentialsRequest.class))).thenReturn(true);

        mockMvc.perform(post("/api/v1/users/validate-credentials")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Valid credentials"));
    }

    @Test
    @DisplayName("Should return UNAUTHORIZED when credentials are invalid")
    void shouldReturnUnauthorizedWhenCredentialsAreInvalid() throws Exception {
        UserCredentialsRequest request = new UserCredentialsRequest(
                "dwaind1",
                "wrong_password");
        when(checkUserCredentialsIsValidUseCase.execute(any(UserCredentialsRequest.class))).thenReturn(false);

        mockMvc.perform(post("/api/v1/users/validate-credentials")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid login or password"));
    }
}

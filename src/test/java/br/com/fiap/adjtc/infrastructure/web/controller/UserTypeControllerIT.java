package br.com.fiap.adjtc.infrastructure.web.controller;

import br.com.fiap.adjtc.application.usecase.*;
import br.com.fiap.adjtc.domain.model.UserType;
import br.com.fiap.adjtc.infrastructure.web.dto.UserTypeRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserTypeController.class)
@DisplayName("UserTypeController")
class UserTypeControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateUserTypeUseCase createUserTypeUseCase;

    @MockitoBean
    private DeleteUserTypeByIdUseCase deleteUserTypeByIdUseCase;

    @MockitoBean
    private GetUserTypeByIdUseCase getUserTypeByIdUseCase;

    @MockitoBean
    private GetUserTypeByNameUseCase getUserTypeByNameUseCase;

    @MockitoBean
    private GetUserTypesUseCase getUserTypesUseCase;

    @MockitoBean
    private UpdateUserTypeUseCase updateUserTypeUseCase;

    private String asJsonString(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Test
    @DisplayName("Should return CREATED when creating valid user type")
    void shouldReturnCreatedWhenCreatingValidUserType() throws Exception {
        UserTypeRequest request = new UserTypeRequest("ADMIN");

        when(createUserTypeUseCase.execute(any(UserType.class))).thenReturn(any(UserType.class));

        mockMvc.perform(post("/api/v1/user-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should return NO_CONTENT when deleting user type by ID")
    void shouldReturnNoContentWhenDeletingExistingUserType() throws Exception {
        Long typeId = 1L;
        doNothing().when(deleteUserTypeByIdUseCase).execute(typeId);

        mockMvc.perform(delete("/api/v1/user-types/{id}", typeId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return OK and user type found by ID")
    void shouldReturnOkAndUserTypeWhenFindingByExistingId() throws Exception {
        Long typeId = 1L;
        UserType userType = UserType.builder()
                .id(typeId)
                .name("OWNER")
                .build();

        when(getUserTypeByIdUseCase.execute(typeId)).thenReturn(userType);

        mockMvc.perform(get("/api/v1/user-types/id/{id}", typeId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(typeId))
                .andExpect(jsonPath("$.name").value("OWNER"));
    }

    @Test
    @DisplayName("Should return OK and user type found by NAME")
    void shouldReturnOkAndUserTypeWhenFindingByExistingName() throws Exception {
        String name = "OWNER";
        UserType userType = UserType.builder()
                .id(1L)
                .name(name)
                .build();

        when(getUserTypeByNameUseCase.execute(name)).thenReturn(userType);

        mockMvc.perform(get("/api/v1/user-types/name/{name}", name)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value(name));
    }

    @Test
    @DisplayName("Should return OK and all found user types")
    void shouldReturnOkAndUserTypeListWhenListingAll() throws Exception {
        UserType adminType = UserType.builder().id(1L).name("OWNER").build();
        UserType clientType = UserType.builder().id(2L).name("CLIENT").build();

        when(getUserTypesUseCase.execute()).thenReturn(List.of(adminType, clientType));

        mockMvc.perform(get("/api/v1/user-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("OWNER"))
                .andExpect(jsonPath("$[1].name").value("CLIENT"));
    }

    @Test
    @DisplayName("Should return NO_CONTENT when updating user type by ID")
    void shouldReturnNoContentWhenUpdatingUserTypeSuccessfully() throws Exception {
        Long typeId = 1L;
        UserTypeRequest request = new UserTypeRequest("CLIENT");
        UserType updatedUserType = UserType.builder().name("CLIENT").build();

        when(updateUserTypeUseCase.execute(eq(typeId), any(UserTypeRequest.class)))
                .thenReturn(Optional.of(updatedUserType));

        mockMvc.perform(put("/api/v1/user-types/{id}", typeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(request)))
                .andExpect(status().isNoContent());
    }
}

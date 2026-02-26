package com.chakray.techtest.presentation.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.chakray.techtest.application.service.UpdateUserCommand;
import com.chakray.techtest.application.service.UserService;
import com.chakray.techtest.domain.exception.InvalidPhoneException;
import com.chakray.techtest.domain.model.Address;
import com.chakray.techtest.domain.model.User;
import com.chakray.techtest.presentation.exception.GlobalExceptionHandler;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class UserControllerPatchTest {

    private MockMvc mockMvc;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnUpdatedUserWhenPatchSucceeds() throws Exception {
        UUID id = UUID.fromString("33333333-3333-3333-3333-333333333333");
        UpdateUserCommand expectedCommand = new UpdateUserCommand(
                "Ana Updated",
                "ana.updated@example.com",
                "5512345678",
                "MOPA800101AB1",
                List.of(new Address("New St", "CDMX", "CDMX", "MX", "99999")));

        User updated = new User(
                id,
                "Ana Updated",
                "ana.updated@example.com",
                "ENCRYPTED_PASSWORD",
                "5512345678",
                "MOPA800101AB1",
                "15-01-2024 11:05",
                List.of(new Address("New St", "CDMX", "CDMX", "MX", "99999")));

        when(userService.patchUpdate(eq(id), eq(expectedCommand)))
                .thenReturn(Optional.of(updated));

        mockMvc.perform(patch("/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ana Updated",
                                  "email": "ana.updated@example.com",
                                  "phone": "5512345678",
                                  "tax_id": "MOPA800101AB1",
                                  "addresses": [
                                    {
                                      "street": "New St",
                                      "city": "CDMX",
                                      "state": "CDMX",
                                      "country": "MX",
                                      "zip_code": "99999"
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Ana Updated"))
                .andExpect(jsonPath("$.email").value("ana.updated@example.com"))
                .andExpect(jsonPath("$.tax_id").value("MOPA800101AB1"))
                .andExpect(jsonPath("$.addresses[0].zip_code").value("99999"))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(userService).patchUpdate(id, expectedCommand);
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        UUID id = UUID.fromString("44444444-4444-4444-4444-444444444444");
        when(userService.patchUpdate(eq(id), eq(new UpdateUserCommand(null, null, null, null, null))))
                .thenReturn(Optional.empty());

        mockMvc.perform(patch("/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("User not found: " + id))
                .andExpect(jsonPath("$.path").value("/users/" + id));

        verify(userService).patchUpdate(id, new UpdateUserCommand(null, null, null, null, null));
    }

    @Test
    void shouldReturnBadRequestOnInvalidInput() throws Exception {
        UUID id = UUID.fromString("55555555-5555-5555-5555-555555555555");
        when(userService.patchUpdate(eq(id), eq(new UpdateUserCommand(null, null, "invalid", null, null))))
                .thenThrow(new InvalidPhoneException("invalid"));

        mockMvc.perform(patch("/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "invalid"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid phone format: invalid"))
                .andExpect(jsonPath("$.path").value("/users/" + id));

        verify(userService).patchUpdate(id, new UpdateUserCommand(null, null, "invalid", null, null));
    }
}

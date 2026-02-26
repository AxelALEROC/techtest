package com.chakray.techtest.presentation.exception;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.chakray.techtest.application.service.CreateUserCommand;
import com.chakray.techtest.application.service.UserService;
import com.chakray.techtest.domain.exception.DuplicateTaxIdException;
import com.chakray.techtest.domain.exception.InvalidSortFieldException;
import com.chakray.techtest.presentation.controller.UserController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class GlobalExceptionHandlerTest {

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
    void shouldMapInvalidInputTo400WithConsistentBody() throws Exception {
        when(userService.list(eq(null), eq("password")))
                .thenThrow(new InvalidSortFieldException("password"));

        mockMvc.perform(get("/users").param("sortedBy", "password"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid sortedBy field: password"))
                .andExpect(jsonPath("$.path").value("/users"));
    }

    @Test
    void shouldMapInvalidCredentialsTo401WithConsistentBody() throws Exception {
        when(userService.login(eq("MOPA800101AB1"), eq("wrong")))
                .thenReturn(java.util.Optional.empty());

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "MOPA800101AB1",
                                  "password": "wrong"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Invalid credentials"))
                .andExpect(jsonPath("$.path").value("/login"));
    }

    @Test
    void shouldMapNotFoundTo404WithConsistentBody() throws Exception {
        when(userService.delete(eq(java.util.UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))))
                .thenReturn(false);

        mockMvc.perform(delete("/users/{id}", "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message", containsString("User not found:")))
                .andExpect(jsonPath("$.path").value("/users/aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"));
    }

    @Test
    void shouldMapDuplicateTaxIdTo409WithConsistentBody() throws Exception {
        CreateUserCommand expectedCommand = new CreateUserCommand(
                "Ana Torres",
                "ana.torres@example.com",
                "Pass1234!",
                "5512345678",
                "MOPA800101AB1");
        when(userService.create(eq(expectedCommand)))
                .thenThrow(new DuplicateTaxIdException("MOPA800101AB1"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ana Torres",
                                  "email": "ana.torres@example.com",
                                  "password": "Pass1234!",
                                  "phone": "5512345678",
                                  "tax_id": "MOPA800101AB1"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("User with taxId already exists: MOPA800101AB1"))
                .andExpect(jsonPath("$.path").value("/users"));
    }
}

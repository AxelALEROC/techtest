package com.chakray.techtest.presentation.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.chakray.techtest.application.service.UserService;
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

class UserControllerLoginTest {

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
    void shouldReturnSanitizedUserResponseWhenCredentialsAreValid() throws Exception {
        User user = new User(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "Ana Torres",
                "ana.torres@example.com",
                "ENCRYPTED_PASSWORD",
                "5512345678",
                "MOPA800101AB1",
                "15-01-2024 11:05",
                List.of(new Address("Main St", "CDMX", "CDMX", "MX", "01234")));

        when(userService.login(eq("MOPA800101AB1"), eq("Pass1234!")))
                .thenReturn(Optional.of(user));

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "MOPA800101AB1",
                                  "password": "Pass1234!"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("11111111-1111-1111-1111-111111111111"))
                .andExpect(jsonPath("$.name").value("Ana Torres"))
                .andExpect(jsonPath("$.tax_id").value("MOPA800101AB1"))
                .andExpect(jsonPath("$.created_at").value("15-01-2024 11:05"))
                .andExpect(jsonPath("$.addresses[0].zip_code").value("01234"))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(userService).login("MOPA800101AB1", "Pass1234!");
    }

    @Test
    void shouldReturnUnauthorizedWhenCredentialsAreInvalid() throws Exception {
        when(userService.login(eq("MOPA800101AB1"), eq("wrong")))
                .thenReturn(Optional.empty());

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
}

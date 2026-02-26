package com.chakray.techtest.presentation.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.chakray.techtest.application.service.CreateUserCommand;
import com.chakray.techtest.application.service.UserService;
import com.chakray.techtest.domain.exception.DuplicateTaxIdException;
import com.chakray.techtest.domain.exception.InvalidTaxIdException;
import com.chakray.techtest.domain.model.Address;
import com.chakray.techtest.domain.model.User;
import com.chakray.techtest.presentation.exception.GlobalExceptionHandler;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class UserControllerCreateTest {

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
    void shouldCreateUserAndReturnSanitizedResponse() throws Exception {
        CreateUserCommand expectedCommand = new CreateUserCommand(
                "Ana Torres",
                "ana.torres@example.com",
                "Pass1234!",
                "5512345678",
                "MOPA800101AB1",
                List.of(new Address("Main St", "CDMX", "CDMX", "MX", "01234")));
        User created = new User(
                UUID.fromString("66666666-6666-6666-6666-666666666666"),
                "Ana Torres",
                "ana.torres@example.com",
                "ENCRYPTED_PASSWORD",
                "5512345678",
                "MOPA800101AB1",
                "15-01-2024 11:05",
                List.of(new Address("Main St", "CDMX", "CDMX", "MX", "01234")));

        when(userService.create(eq(expectedCommand))).thenReturn(created);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ana Torres",
                                  "email": "ana.torres@example.com",
                                  "password": "Pass1234!",
                                  "phone": "5512345678",
                                  "tax_id": "MOPA800101AB1",
                                  "addresses": [
                                    {
                                      "street": "Main St",
                                      "city": "CDMX",
                                      "state": "CDMX",
                                      "country": "MX",
                                      "zip_code": "01234"
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("66666666-6666-6666-6666-666666666666"))
                .andExpect(jsonPath("$.name").value("Ana Torres"))
                .andExpect(jsonPath("$.tax_id").value("MOPA800101AB1"))
                .andExpect(jsonPath("$.created_at").value("15-01-2024 11:05"))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(userService).create(expectedCommand);
    }

    @Test
    void shouldReturnConflictOnDuplicateTaxId() throws Exception {
        CreateUserCommand expectedCommand = new CreateUserCommand(
                "Ana Torres",
                "ana.torres@example.com",
                "Pass1234!",
                "5512345678",
                "MOPA800101AB1",
                List.of());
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

        verify(userService).create(expectedCommand);
    }

    @Test
    void shouldReturnBadRequestOnValidationError() throws Exception {
        CreateUserCommand expectedCommand = new CreateUserCommand(
                "Ana Torres",
                "ana.torres@example.com",
                "Pass1234!",
                "5512345678",
                "invalid",
                List.of());
        when(userService.create(eq(expectedCommand)))
                .thenThrow(new InvalidTaxIdException("invalid"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ana Torres",
                                  "email": "ana.torres@example.com",
                                  "password": "Pass1234!",
                                  "phone": "5512345678",
                                  "tax_id": "invalid"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid taxId format: invalid"))
                .andExpect(jsonPath("$.path").value("/users"));

        verify(userService).create(expectedCommand);
    }
}

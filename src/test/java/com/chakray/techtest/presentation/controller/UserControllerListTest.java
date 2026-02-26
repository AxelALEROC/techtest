package com.chakray.techtest.presentation.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.chakray.techtest.application.service.UserService;
import com.chakray.techtest.domain.exception.InvalidFilterSyntaxException;
import com.chakray.techtest.domain.exception.InvalidSortFieldException;
import com.chakray.techtest.domain.model.Address;
import com.chakray.techtest.domain.model.User;
import com.chakray.techtest.presentation.exception.GlobalExceptionHandler;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class UserControllerListTest {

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
    void shouldListUsersWhenFilterAndSortedByAreProvidedTogether() throws Exception {
        when(userService.list(eq("name+co+an"), eq("name"))).thenReturn(List.of(
                new User(
                        UUID.fromString("77777777-7777-7777-7777-777777777777"),
                        "Ana Torres",
                        "ana@example.com",
                        "ENCRYPTED_PASSWORD",
                        "5512345678",
                        "MOPA800101AB1",
                        "15-01-2024 11:05",
                        List.of(new Address("Main St", "CDMX", "CDMX", "MX", "01234"))),
                new User(
                        UUID.fromString("88888888-8888-8888-8888-888888888888"),
                        "Andres Ruiz",
                        "andres@example.com",
                        "ANOTHER_ENCRYPTED_PASSWORD",
                        "5512345670",
                        "GODE561231GR8",
                        "15-01-2024 11:06",
                        List.of())));

        mockMvc.perform(get("/users")
                        .param("filter", "name+co+an")
                        .param("sortedBy", "name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ana Torres"))
                .andExpect(jsonPath("$[0].tax_id").value("MOPA800101AB1"))
                .andExpect(jsonPath("$[0].addresses[0].zip_code").value("01234"))
                .andExpect(jsonPath("$[0].password").doesNotExist())
                .andExpect(jsonPath("$[1].name").value("Andres Ruiz"))
                .andExpect(jsonPath("$[1].password").doesNotExist());

        verify(userService).list("name+co+an", "name");
    }

    @Test
    void shouldReturnBadRequestWhenSortedByIsInvalid() throws Exception {
        when(userService.list(eq(null), eq("password")))
                .thenThrow(new InvalidSortFieldException("password"));

        mockMvc.perform(get("/users").param("sortedBy", "password"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid sortedBy field: password"))
                .andExpect(jsonPath("$.path").value("/users"));

        verify(userService).list(null, "password");
    }

    @Test
    void shouldReturnBadRequestWhenFilterIsInvalid() throws Exception {
        when(userService.list(eq("name+eq+"), eq(null)))
                .thenThrow(new InvalidFilterSyntaxException("name+eq+"));

        mockMvc.perform(get("/users").param("filter", "name+eq+"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid filter syntax. Expected 'field+op+value'. Received: name+eq+"))
                .andExpect(jsonPath("$.path").value("/users"));

        verify(userService).list("name+eq+", null);
    }
}

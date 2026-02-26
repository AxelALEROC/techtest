package com.chakray.techtest.presentation.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserResponseSerializationTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldNeverSerializePasswordField() throws Exception {
        UserResponse response = new UserResponse(
                UUID.fromString("99999999-9999-9999-9999-999999999999"),
                "Ana Torres",
                "ana@example.com",
                "5512345678",
                "MOPA800101AB1",
                "15-01-2024 11:05",
                List.of(new AddressResponse("Main St", "CDMX", "CDMX", "MX", "01234")));

        String json = objectMapper.writeValueAsString(response);

        assertFalse(json.contains("\"password\""));
        assertTrue(json.contains("\"tax_id\""));
        assertTrue(json.contains("\"created_at\""));
        assertTrue(json.contains("\"zip_code\""));
    }
}

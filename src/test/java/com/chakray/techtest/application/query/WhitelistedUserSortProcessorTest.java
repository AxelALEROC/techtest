package com.chakray.techtest.application.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.chakray.techtest.domain.exception.InvalidSortFieldException;
import com.chakray.techtest.domain.model.User;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class WhitelistedUserSortProcessorTest {

    private final WhitelistedUserSortProcessor processor = new WhitelistedUserSortProcessor();

    @Test
    void shouldSortByNameFromWhitelist() {
        List<User> result = processor.apply(users(), "name");

        assertEquals(List.of("Ana", "Luis", "Zoe"), result.stream().map(User::name).toList());
    }

    @Test
    void shouldSortBySnakeCaseCreatedAt() {
        List<User> result = processor.apply(users(), "created_at");

        assertEquals(
                List.of("01-01-2024 09:00", "01-01-2024 10:00", "01-01-2024 11:00"),
                result.stream().map(User::createdAt).toList());
    }

    @Test
    void shouldTrimAndIgnoreCaseForFieldName() {
        List<User> result = processor.apply(users(), "  TAX_ID ");

        assertEquals(
                List.of("AAA010101AAA", "MOPA800101AB1", "ZZZ010101ZZZ"),
                result.stream().map(User::taxId).toList());
    }

    @Test
    void shouldThrowForInvalidSortField() {
        assertThrows(InvalidSortFieldException.class, () -> processor.apply(users(), "password"));
    }

    private List<User> users() {
        return List.of(
                new User(uuid("00000000-0000-0000-0000-000000000002"), "Zoe", "zoe@example.com", "enc", "555", "ZZZ010101ZZZ", "01-01-2024 11:00", List.of()),
                new User(uuid("00000000-0000-0000-0000-000000000003"), "Ana", "ana@example.com", "enc", "111", "AAA010101AAA", "01-01-2024 09:00", List.of()),
                new User(uuid("00000000-0000-0000-0000-000000000001"), "Luis", "luis@example.com", "enc", "333", "MOPA800101AB1", "01-01-2024 10:00", List.of()));
    }

    private UUID uuid(String value) {
        return UUID.fromString(value);
    }
}

package com.chakray.techtest.application.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.chakray.techtest.domain.exception.InvalidFilterFieldException;
import com.chakray.techtest.domain.exception.InvalidFilterOperatorException;
import com.chakray.techtest.domain.exception.InvalidFilterSyntaxException;
import com.chakray.techtest.domain.model.User;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SupportedFieldUserFilterProcessorTest {

    private final SupportedFieldUserFilterProcessor processor =
            new SupportedFieldUserFilterProcessor(new UserFilterParser());

    @Test
    void shouldFilterContainsCaseInsensitive() {
        List<User> result = processor.apply(users(), "name co an");

        assertEquals(List.of("Ana", "Andres"), result.stream().map(User::name).toList());
    }

    @Test
    void shouldFilterEqualsByTaxIdUsingSnakeCaseField() {
        List<User> result = processor.apply(users(), "tax_id eq mopa800101ab1");

        assertEquals(List.of("Ana"), result.stream().map(User::name).toList());
    }

    @Test
    void shouldFilterStartsWith() {
        List<User> result = processor.apply(users(), "email sw an");

        assertEquals(List.of("Ana", "Andres"), result.stream().map(User::name).toList());
    }

    @Test
    void shouldFilterEndsWith() {
        List<User> result = processor.apply(users(), "email ew example.com");

        assertEquals(List.of("Ana", "Luis"), result.stream().map(User::name).toList());
    }

    @Test
    void shouldAcceptPlusSeparatedSyntaxForCurrentParser() {
        List<User> result = processor.apply(users(), "name+eq+ana");

        assertEquals(List.of("Ana"), result.stream().map(User::name).toList());
    }

    @Test
    void shouldThrowForInvalidField() {
        assertThrows(InvalidFilterFieldException.class, () -> processor.apply(users(), "password eq x"));
    }

    @Test
    void shouldThrowForInvalidOperator() {
        assertThrows(InvalidFilterOperatorException.class, () -> processor.apply(users(), "name ne ana"));
    }

    @Test
    void shouldThrowForInvalidSyntax() {
        assertThrows(InvalidFilterSyntaxException.class, () -> processor.apply(users(), "name+eq"));
    }

    private List<User> users() {
        return List.of(
                new User(uuid("00000000-0000-0000-0000-000000000001"), "Ana", "ana@example.com", "enc", "111", "MOPA800101AB1", "01-01-2024 10:00", List.of()),
                new User(uuid("00000000-0000-0000-0000-000000000002"), "Luis", "luis@example.com", "enc", "222", "GODE561231GR8", "01-01-2024 10:01", List.of()),
                new User(uuid("00000000-0000-0000-0000-000000000003"), "Andres", "andres@test.org", "enc", "333", "XAXX010101000", "01-01-2024 10:02", List.of()));
    }

    private UUID uuid(String value) {
        return UUID.fromString(value);
    }
}

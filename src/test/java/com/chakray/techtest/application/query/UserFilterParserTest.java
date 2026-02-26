package com.chakray.techtest.application.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.chakray.techtest.domain.exception.InvalidFilterSyntaxException;
import org.junit.jupiter.api.Test;

class UserFilterParserTest {

    private final UserFilterParser parser = new UserFilterParser();

    @Test
    void shouldParsePlusSeparatedFilter() {
        ParsedUserFilter parsed = parser.parse("name+co+john");

        assertEquals("name", parsed.field());
        assertEquals("co", parsed.operator());
        assertEquals("john", parsed.value());
    }

    @Test
    void shouldParseWhitespaceSeparatedFilter() {
        ParsedUserFilter parsed = parser.parse("email sw example");

        assertEquals("email", parsed.field());
        assertEquals("sw", parsed.operator());
        assertEquals("example", parsed.value());
    }

    @Test
    void shouldKeepValueAfterSecondSeparatorEvenIfContainsPlus() {
        ParsedUserFilter parsed = parser.parse("name+eq+a+b");

        assertEquals("name", parsed.field());
        assertEquals("eq", parsed.operator());
        assertEquals("a+b", parsed.value());
    }

    @Test
    void shouldThrowClearErrorForMissingValue() {
        InvalidFilterSyntaxException ex =
                assertThrows(InvalidFilterSyntaxException.class, () -> parser.parse("name+eq+"));

        assertEquals(
                "Invalid filter syntax. Expected 'field+op+value'. Received: name+eq+",
                ex.getMessage());
    }

    @Test
    void shouldThrowClearErrorForBlankInput() {
        InvalidFilterSyntaxException ex =
                assertThrows(InvalidFilterSyntaxException.class, () -> parser.parse("   "));

        assertEquals(
                "Invalid filter syntax. Expected 'field+op+value'. Received:    ",
                ex.getMessage());
    }

    @Test
    void shouldThrowClearErrorForMissingOperator() {
        InvalidFilterSyntaxException ex =
                assertThrows(InvalidFilterSyntaxException.class, () -> parser.parse("name++john"));

        assertEquals(
                "Invalid filter syntax. Expected 'field+op+value'. Received: name++john",
                ex.getMessage());
    }
}

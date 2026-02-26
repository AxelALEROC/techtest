package com.chakray.techtest.application.query;

import com.chakray.techtest.domain.exception.InvalidFilterSyntaxException;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class UserFilterParser {

    public ParsedUserFilter parse(String filter) {
        Objects.requireNonNull(filter, "filter must not be null");
        String input = filter.trim();
        if (input.isBlank()) {
            throw new InvalidFilterSyntaxException(filter);
        }

        ParsedUserFilter parsed = input.contains("+")
                ? parsePlusSeparated(input, filter)
                : parseWhitespaceSeparated(input, filter);

        if (isBlank(parsed.field()) || isBlank(parsed.operator()) || isBlank(parsed.value())) {
            throw new InvalidFilterSyntaxException(filter);
        }

        return new ParsedUserFilter(
                parsed.field().trim(),
                parsed.operator().trim(),
                parsed.value().trim());
    }

    private ParsedUserFilter parsePlusSeparated(String input, String original) {
        int first = input.indexOf('+');
        int second = first < 0 ? -1 : input.indexOf('+', first + 1);
        if (first <= 0 || second <= first + 1 || second == input.length() - 1) {
            throw new InvalidFilterSyntaxException(original);
        }

        String field = input.substring(0, first);
        String operator = input.substring(first + 1, second);
        String value = input.substring(second + 1);
        return new ParsedUserFilter(field, operator, value);
    }

    private ParsedUserFilter parseWhitespaceSeparated(String input, String original) {
        String[] parts = input.split("\\s+", 3);
        if (parts.length != 3) {
            throw new InvalidFilterSyntaxException(original);
        }
        return new ParsedUserFilter(parts[0], parts[1], parts[2]);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

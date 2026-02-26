package com.chakray.techtest.application.query;

import com.chakray.techtest.domain.exception.InvalidFilterFieldException;
import com.chakray.techtest.domain.exception.InvalidFilterOperatorException;
import com.chakray.techtest.domain.model.User;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import org.springframework.stereotype.Component;

@Component
public class SupportedFieldUserFilterProcessor implements UserFilterProcessor {

    private static final Map<String, Function<User, String>> FIELD_EXTRACTORS = Map.of(
            "id", user -> user.id() == null ? "" : user.id().toString(),
            "name", user -> nullSafe(user.name()),
            "email", user -> nullSafe(user.email()),
            "phone", user -> nullSafe(user.phone()),
            "tax_id", user -> nullSafe(user.taxId()),
            "created_at", user -> nullSafe(user.createdAt()));

    @Override
    public List<User> apply(List<User> users, String filter) {
        Objects.requireNonNull(users, "users must not be null");
        Objects.requireNonNull(filter, "filter must not be null");

        String[] parts = normalizeInput(filter).split("\\s+", 3);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid filter syntax");
        }

        String field = parts[0].toLowerCase();
        String operator = parts[1].toLowerCase();
        String value = parts[2];

        Function<User, String> extractor = FIELD_EXTRACTORS.get(field);
        if (extractor == null) {
            throw new InvalidFilterFieldException(parts[0]);
        }

        Predicate<String> predicate = predicateFor(operator, value);
        return users.stream()
                .map(User::copy)
                .filter(user -> predicate.test(extractor.apply(user)))
                .map(User::copy)
                .toList();
    }

    private Predicate<String> predicateFor(String operator, String rawValue) {
        String expected = rawValue.toLowerCase();
        return switch (operator) {
            case "co" -> actual -> nullSafe(actual).toLowerCase().contains(expected);
            case "eq" -> actual -> nullSafe(actual).toLowerCase().equals(expected);
            case "sw" -> actual -> nullSafe(actual).toLowerCase().startsWith(expected);
            case "ew" -> actual -> nullSafe(actual).toLowerCase().endsWith(expected);
            default -> throw new InvalidFilterOperatorException(operator);
        };
    }

    private String normalizeInput(String filter) {
        return filter.trim().replace('+', ' ');
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }
}

package com.chakray.techtest.application.query;

import com.chakray.techtest.domain.exception.InvalidSortFieldException;
import com.chakray.techtest.domain.model.User;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class WhitelistedUserSortProcessor implements UserSortProcessor {

    private static final Map<String, Comparator<User>> COMPARATORS = Map.of(
            "email", Comparator.comparing(user -> nullSafeLower(user.email())),
            "id", Comparator.comparing(User::id, Comparator.nullsLast(UUID::compareTo)),
            "name", Comparator.comparing(user -> nullSafeLower(user.name())),
            "phone", Comparator.comparing(user -> nullSafe(user.phone())),
            "tax_id", Comparator.comparing(user -> nullSafeUpper(user.taxId())),
            "created_at", Comparator.comparing(user -> nullSafe(user.createdAt())));

    @Override
    public List<User> apply(List<User> users, String sortedBy) {
        Objects.requireNonNull(users, "users must not be null");
        Objects.requireNonNull(sortedBy, "sortedBy must not be null");

        String normalizedField = sortedBy.trim().toLowerCase();
        Comparator<User> comparator = COMPARATORS.get(normalizedField);
        if (comparator == null) {
            throw new InvalidSortFieldException(sortedBy);
        }

        return users.stream()
                .map(User::copy)
                .sorted(comparator)
                .map(User::copy)
                .toList();
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private static String nullSafeLower(String value) {
        return nullSafe(value).toLowerCase();
    }

    private static String nullSafeUpper(String value) {
        return nullSafe(value).toUpperCase();
    }
}

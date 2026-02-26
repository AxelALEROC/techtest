package com.chakray.techtest.application.query;

import com.chakray.techtest.domain.model.User;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class UserListQueryOrchestrator {

    private final UserFilterProcessor userFilterProcessor;
    private final UserSortProcessor userSortProcessor;

    public UserListQueryOrchestrator(
            UserFilterProcessor userFilterProcessor,
            UserSortProcessor userSortProcessor) {
        this.userFilterProcessor = userFilterProcessor;
        this.userSortProcessor = userSortProcessor;
    }

    public List<User> apply(List<User> users, String filter, String sortedBy) {
        Objects.requireNonNull(users, "users must not be null");

        List<User> result = users.stream().map(User::copy).toList();

        if (hasText(filter)) {
            result = userFilterProcessor.apply(result, filter);
        }

        if (hasText(sortedBy)) {
            result = userSortProcessor.apply(result, sortedBy);
        }

        return result.stream().map(User::copy).toList();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}

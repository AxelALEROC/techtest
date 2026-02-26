package com.chakray.techtest.application.query;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.chakray.techtest.domain.model.User;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserListQueryOrchestratorTest {

    @Test
    void shouldApplyFilterBeforeSortWhenBothArePresent() {
        List<String> executionOrder = new ArrayList<>();
        List<User> sortInputCapture = new ArrayList<>();

        UserFilterProcessor filterProcessor = (users, filter) -> {
            executionOrder.add("filter:" + filter);
            return List.of(users.get(0));
        };
        UserSortProcessor sortProcessor = (users, sortedBy) -> {
            executionOrder.add("sort:" + sortedBy);
            sortInputCapture.addAll(users);
            return users;
        };

        UserListQueryOrchestrator orchestrator = new UserListQueryOrchestrator(filterProcessor, sortProcessor);

        List<User> result = orchestrator.apply(sampleUsers(), "name co ana", "name");

        assertEquals(List.of("filter:name co ana", "sort:name"), executionOrder);
        assertEquals(1, sortInputCapture.size());
        assertEquals(1, result.size());
    }

    @Test
    void shouldOnlyFilterWhenSortedByIsBlank() {
        List<String> executionOrder = new ArrayList<>();

        UserFilterProcessor filterProcessor = (users, filter) -> {
            executionOrder.add("filter");
            return users;
        };
        UserSortProcessor sortProcessor = (users, sortedBy) -> {
            executionOrder.add("sort");
            return users;
        };

        UserListQueryOrchestrator orchestrator = new UserListQueryOrchestrator(filterProcessor, sortProcessor);

        orchestrator.apply(sampleUsers(), "email co example", "   ");

        assertEquals(List.of("filter"), executionOrder);
    }

    @Test
    void shouldOnlySortWhenFilterIsNull() {
        List<String> executionOrder = new ArrayList<>();

        UserFilterProcessor filterProcessor = (users, filter) -> {
            executionOrder.add("filter");
            return users;
        };
        UserSortProcessor sortProcessor = (users, sortedBy) -> {
            executionOrder.add("sort");
            return users;
        };

        UserListQueryOrchestrator orchestrator = new UserListQueryOrchestrator(filterProcessor, sortProcessor);

        orchestrator.apply(sampleUsers(), null, "created_at");

        assertEquals(List.of("sort"), executionOrder);
    }

    private List<User> sampleUsers() {
        return List.of(
                new User(UUID.randomUUID(), "Ana", "ana@example.com", "enc", "5512345678", "MOPA800101AB1", "01-01-2024 10:00", List.of()),
                new User(UUID.randomUUID(), "Luis", "luis@example.com", "enc", "5511111111", "GODE561231GR8", "01-01-2024 10:01", List.of()));
    }
}

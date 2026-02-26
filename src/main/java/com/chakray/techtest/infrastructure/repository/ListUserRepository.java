package com.chakray.techtest.infrastructure.repository;

import com.chakray.techtest.domain.model.User;
import com.chakray.techtest.domain.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class ListUserRepository implements UserRepository {

    private final List<User> users = new ArrayList<>();

    @Override
    public synchronized User save(User user) {
        Objects.requireNonNull(user, "user must not be null");

        User copyToStore = user.copy();
        int index = indexOfId(copyToStore.id());
        if (index >= 0) {
            users.set(index, copyToStore);
        } else {
            users.add(copyToStore);
        }

        return copyToStore.copy();
    }

    @Override
    public synchronized List<User> findAll() {
        return users.stream()
                .map(User::copy)
                .toList();
    }

    @Override
    public synchronized Optional<User> findById(UUID id) {
        Objects.requireNonNull(id, "id must not be null");
        return users.stream()
                .filter(user -> user.id().equals(id))
                .findFirst()
                .map(User::copy);
    }

    @Override
    public synchronized boolean deleteById(UUID id) {
        Objects.requireNonNull(id, "id must not be null");
        return users.removeIf(user -> user.id().equals(id));
    }

    @Override
    public synchronized boolean existsByTaxId(String taxId) {
        Objects.requireNonNull(taxId, "taxId must not be null");
        return users.stream().anyMatch(user -> user.taxId().equals(taxId));
    }

    @Override
    public synchronized Optional<User> findByTaxId(String taxId) {
        Objects.requireNonNull(taxId, "taxId must not be null");
        return users.stream()
                .filter(user -> user.taxId().equals(taxId))
                .findFirst()
                .map(User::copy);
    }

    private int indexOfId(UUID id) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }
}

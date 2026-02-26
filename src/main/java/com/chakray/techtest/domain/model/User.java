package com.chakray.techtest.domain.model;

import java.util.Objects;
import java.util.UUID;

public record User(UUID id, String taxId) {

    public User {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(taxId, "taxId must not be null");
    }

    public User copy() {
        return new User(id, taxId);
    }
}

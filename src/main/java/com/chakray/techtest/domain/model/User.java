package com.chakray.techtest.domain.model;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record User(
        UUID id,
        String name,
        String email,
        String password,
        String phone,
        String taxId,
        String createdAt,
        List<Address> addresses) {

    public User {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(taxId, "taxId must not be null");
        addresses = addresses == null
                ? List.of()
                : addresses.stream().map(Address::copy).toList();
    }

    public User(UUID id, String taxId) {
        this(id, null, null, null, null, taxId, null, List.of());
    }

    public User copy() {
        return new User(id, name, email, password, phone, taxId, createdAt, addresses);
    }
}

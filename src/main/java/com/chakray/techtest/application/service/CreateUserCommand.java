package com.chakray.techtest.application.service;

import com.chakray.techtest.domain.model.Address;
import java.util.List;

public record CreateUserCommand(
        String name,
        String email,
        String password,
        String phone,
        String taxId,
        List<Address> addresses) {

    public CreateUserCommand {
        addresses = addresses == null ? List.of() : addresses.stream().map(Address::copy).toList();
    }

    public CreateUserCommand(
            String name,
            String email,
            String password,
            String phone,
            String taxId) {
        this(name, email, password, phone, taxId, List.of());
    }
}

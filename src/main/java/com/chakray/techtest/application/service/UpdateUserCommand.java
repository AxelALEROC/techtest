package com.chakray.techtest.application.service;

import com.chakray.techtest.domain.model.Address;
import java.util.List;

public record UpdateUserCommand(
        String name,
        String email,
        String phone,
        String taxId,
        List<Address> addresses) {

    public UpdateUserCommand {
        addresses = addresses == null ? null : addresses.stream().map(Address::copy).toList();
    }
}

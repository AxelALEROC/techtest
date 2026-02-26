package com.chakray.techtest.domain.model;

public record Address(
        String street,
        String city,
        String state,
        String country,
        String zipCode) {

    public Address copy() {
        return new Address(street, city, state, country, zipCode);
    }
}

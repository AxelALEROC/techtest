package com.chakray.techtest.presentation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AddressRequest(
        String street,
        String city,
        String state,
        String country,
        @JsonProperty("zip_code") String zipCode) {
}

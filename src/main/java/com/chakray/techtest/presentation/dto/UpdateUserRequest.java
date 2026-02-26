package com.chakray.techtest.presentation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record UpdateUserRequest(
        String name,
        String email,
        String phone,
        @JsonProperty("tax_id") String taxId,
        List<AddressRequest> addresses) {
}

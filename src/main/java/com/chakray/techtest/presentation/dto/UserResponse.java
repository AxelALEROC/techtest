package com.chakray.techtest.presentation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        String phone,
        @JsonProperty("tax_id") String taxId,
        @JsonProperty("created_at") String createdAt,
        List<AddressResponse> addresses) {
}

package com.chakray.techtest.presentation.controller;

import com.chakray.techtest.application.service.UserService;
import com.chakray.techtest.domain.model.Address;
import com.chakray.techtest.domain.model.User;
import com.chakray.techtest.presentation.dto.AddressResponse;
import com.chakray.techtest.presentation.dto.LoginRequest;
import com.chakray.techtest.presentation.dto.UserResponse;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@RequestBody LoginRequest request) {
        return userService.login(request.username(), request.password())
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.id(),
                user.name(),
                user.email(),
                user.phone(),
                user.taxId(),
                user.createdAt(),
                user.addresses().stream().map(this::toAddressResponse).toList());
    }

    private AddressResponse toAddressResponse(Address address) {
        return new AddressResponse(
                address.street(),
                address.city(),
                address.state(),
                address.country(),
                address.zipCode());
    }
}

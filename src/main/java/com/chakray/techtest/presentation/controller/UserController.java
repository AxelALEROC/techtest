package com.chakray.techtest.presentation.controller;

import com.chakray.techtest.application.service.CreateUserCommand;
import com.chakray.techtest.application.service.UpdateUserCommand;
import com.chakray.techtest.application.service.UserService;
import com.chakray.techtest.domain.exception.InvalidCredentialsException;
import com.chakray.techtest.domain.exception.UserNotFoundException;
import com.chakray.techtest.domain.model.Address;
import com.chakray.techtest.domain.model.User;
import com.chakray.techtest.presentation.dto.AddressRequest;
import com.chakray.techtest.presentation.dto.AddressResponse;
import com.chakray.techtest.presentation.dto.CreateUserRequest;
import com.chakray.techtest.presentation.dto.LoginRequest;
import com.chakray.techtest.presentation.dto.UpdateUserRequest;
import com.chakray.techtest.presentation.dto.UserResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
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
                .orElseThrow(InvalidCredentialsException::new);
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> create(@RequestBody CreateUserRequest request) {
        User createdUser = userService.create(toCreateCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(createdUser));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> list(
            @RequestParam(required = false) String sortedBy,
            @RequestParam(required = false) String filter) {
        List<UserResponse> users = userService.list(filter, sortedBy)
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!userService.delete(id)) {
            throw new UserNotFoundException(id);
        }
        return ResponseEntity.noContent()
                .header(HttpHeaders.CONTENT_LENGTH, "0")
                .build();
    }

    @PatchMapping("/users/{id}")
    public ResponseEntity<UserResponse> patchUpdate(
            @PathVariable UUID id,
            @RequestBody UpdateUserRequest request) {
        User updatedUser = userService.patchUpdate(id, toUpdateCommand(request))
                .orElseThrow(() -> new UserNotFoundException(id));
        return ResponseEntity.ok(toResponse(updatedUser));
    }

    private UserResponse toResponse(User user) {
        // Sanitize domain output: API responses must never expose the stored password.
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

    private UpdateUserCommand toUpdateCommand(UpdateUserRequest request) {
        return new UpdateUserCommand(
                request.name(),
                request.email(),
                request.phone(),
                request.taxId(),
                request.addresses() == null
                        ? null
                        : request.addresses().stream().map(this::toAddress).toList());
    }

    private CreateUserCommand toCreateCommand(CreateUserRequest request) {
        return new CreateUserCommand(
                request.name(),
                request.email(),
                request.password(),
                request.phone(),
                request.taxId(),
                request.addresses() == null
                        ? List.of()
                        : request.addresses().stream().map(this::toAddress).toList());
    }

    private Address toAddress(AddressRequest addressRequest) {
        return new Address(
                addressRequest.street(),
                addressRequest.city(),
                addressRequest.state(),
                addressRequest.country(),
                addressRequest.zipCode());
    }
}

package com.chakray.techtest.application.service;

public record CreateUserCommand(
        String name,
        String email,
        String password,
        String phone,
        String taxId) {
}

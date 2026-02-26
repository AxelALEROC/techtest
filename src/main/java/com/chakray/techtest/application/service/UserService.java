package com.chakray.techtest.application.service;

public interface UserService {

    boolean existsByTaxId(String taxId);

    void create(CreateUserCommand command);
}

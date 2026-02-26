package com.chakray.techtest.application.service;

import com.chakray.techtest.domain.model.User;
import java.util.Optional;

public interface UserService {

    boolean existsByTaxId(String taxId);

    void create(CreateUserCommand command);

    Optional<User> login(String taxId, String password);
}

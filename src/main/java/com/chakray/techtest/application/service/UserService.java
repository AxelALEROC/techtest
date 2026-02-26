package com.chakray.techtest.application.service;

import com.chakray.techtest.domain.model.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {

    boolean existsByTaxId(String taxId);

    User create(CreateUserCommand command);

    Optional<User> patchUpdate(UUID id, UpdateUserCommand command);

    boolean delete(UUID id);

    List<User> list(String filter, String sortedBy);

    Optional<User> login(String taxId, String password);
}

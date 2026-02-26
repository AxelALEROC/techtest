package com.chakray.techtest.domain.repository;

import com.chakray.techtest.domain.model.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    User save(User user);

    List<User> findAll();

    Optional<User> findById(UUID id);

    boolean deleteById(UUID id);

    boolean existsByTaxId(String taxId);

    Optional<User> findByTaxId(String taxId);
}

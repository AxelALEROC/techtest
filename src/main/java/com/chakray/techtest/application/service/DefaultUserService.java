package com.chakray.techtest.application.service;

import com.chakray.techtest.application.validation.PhoneValidator;
import com.chakray.techtest.domain.exception.DuplicateTaxIdException;
import com.chakray.techtest.domain.model.User;
import com.chakray.techtest.domain.repository.UserRepository;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class DefaultUserService implements UserService {

    private final UserRepository userRepository;
    private final PhoneValidator phoneValidator;

    public DefaultUserService(UserRepository userRepository, PhoneValidator phoneValidator) {
        this.userRepository = userRepository;
        this.phoneValidator = phoneValidator;
    }

    @Override
    public boolean existsByTaxId(String taxId) {
        return userRepository.existsByTaxId(Objects.requireNonNull(taxId, "taxId must not be null"));
    }

    @Override
    public void create(CreateUserCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        String taxId = Objects.requireNonNull(command.taxId(), "taxId must not be null");
        if (userRepository.existsByTaxId(taxId)) {
            throw new DuplicateTaxIdException(taxId);
        }
        String normalizedPhone = phoneValidator.normalizeAndValidate(command.phone());

        User user = new User(
                UUID.randomUUID(),
                command.name(),
                command.email(),
                command.password(),
                normalizedPhone,
                taxId,
                null,
                List.of());

        userRepository.save(user);
    }
}

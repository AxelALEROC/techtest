package com.chakray.techtest.application.service;

import com.chakray.techtest.application.validation.PhoneValidator;
import com.chakray.techtest.application.validation.TaxIdValidator;
import com.chakray.techtest.domain.exception.DuplicateTaxIdException;
import com.chakray.techtest.domain.model.User;
import com.chakray.techtest.domain.repository.UserRepository;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class DefaultUserService implements UserService {

    private final UserRepository userRepository;
    private final PhoneValidator phoneValidator;
    private final TaxIdValidator taxIdValidator;
    private final CryptoService cryptoService;
    private final TimeProvider timeProvider;

    public DefaultUserService(
            UserRepository userRepository,
            PhoneValidator phoneValidator,
            TaxIdValidator taxIdValidator,
            CryptoService cryptoService,
            TimeProvider timeProvider) {
        this.userRepository = userRepository;
        this.phoneValidator = phoneValidator;
        this.taxIdValidator = taxIdValidator;
        this.cryptoService = cryptoService;
        this.timeProvider = timeProvider;
    }

    @Override
    public boolean existsByTaxId(String taxId) {
        String normalizedTaxId = taxIdValidator.normalizeAndValidate(taxId);
        return userRepository.existsByTaxId(normalizedTaxId);
    }

    @Override
    public void create(CreateUserCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        String taxId = taxIdValidator.normalizeAndValidate(command.taxId());
        if (userRepository.existsByTaxId(taxId)) {
            throw new DuplicateTaxIdException(taxId);
        }
        String normalizedPhone = phoneValidator.normalizeAndValidate(command.phone());
        String encryptedPassword = cryptoService.encrypt(command.password());
        String createdAt = timeProvider.nowFormatted();

        User user = new User(
                UUID.randomUUID(),
                command.name(),
                command.email(),
                encryptedPassword,
                normalizedPhone,
                taxId,
                createdAt,
                List.of());

        userRepository.save(user);
    }

    @Override
    public Optional<User> login(String taxId, String password) {
        Objects.requireNonNull(password, "password must not be null");
        String normalizedTaxId = taxIdValidator.normalizeAndValidate(taxId);

        return userRepository.findByTaxId(normalizedTaxId)
                .filter(user -> user.password() != null)
                .filter(user -> cryptoService.decrypt(user.password()).equals(password));
    }
}

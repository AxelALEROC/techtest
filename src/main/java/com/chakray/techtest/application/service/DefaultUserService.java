package com.chakray.techtest.application.service;

import com.chakray.techtest.application.query.UserListQueryOrchestrator;
import com.chakray.techtest.application.validation.PhoneValidator;
import com.chakray.techtest.application.validation.TaxIdValidator;
import com.chakray.techtest.domain.exception.DuplicateTaxIdException;
import com.chakray.techtest.domain.model.Address;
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
    private final UserListQueryOrchestrator userListQueryOrchestrator;

    public DefaultUserService(
            UserRepository userRepository,
            PhoneValidator phoneValidator,
            TaxIdValidator taxIdValidator,
            CryptoService cryptoService,
            TimeProvider timeProvider,
            UserListQueryOrchestrator userListQueryOrchestrator) {
        this.userRepository = userRepository;
        this.phoneValidator = phoneValidator;
        this.taxIdValidator = taxIdValidator;
        this.cryptoService = cryptoService;
        this.timeProvider = timeProvider;
        this.userListQueryOrchestrator = userListQueryOrchestrator;
    }

    @Override
    public boolean existsByTaxId(String taxId) {
        String normalizedTaxId = taxIdValidator.normalizeAndValidate(taxId);
        return userRepository.existsByTaxId(normalizedTaxId);
    }

    @Override
    public User create(CreateUserCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        String taxId = taxIdValidator.normalizeAndValidate(command.taxId());
        if (userRepository.existsByTaxId(taxId)) {
            throw new DuplicateTaxIdException(taxId);
        }
        Objects.requireNonNull(command.password(), "password must not be null");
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
                copyAddresses(command.addresses()));

        return userRepository.save(user);
    }

    @Override
    public Optional<User> patchUpdate(UUID id, UpdateUserCommand command) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(command, "command must not be null");

        return userRepository.findById(id)
                .map(existing -> {
                    String updatedTaxId = existing.taxId();
                    if (command.taxId() != null) {
                        updatedTaxId = taxIdValidator.normalizeAndValidate(command.taxId());
                        if (!updatedTaxId.equals(existing.taxId()) && userRepository.existsByTaxId(updatedTaxId)) {
                            throw new DuplicateTaxIdException(updatedTaxId);
                        }
                    }

                    String updatedPhone = existing.phone();
                    if (command.phone() != null) {
                        updatedPhone = phoneValidator.normalizeAndValidate(command.phone());
                    }

                    List<Address> updatedAddresses = command.addresses() != null
                            ? copyAddresses(command.addresses())
                            : existing.addresses();

                    User updated = new User(
                            existing.id(),
                            command.name() != null ? command.name() : existing.name(),
                            command.email() != null ? command.email() : existing.email(),
                            existing.password(),
                            updatedPhone,
                            updatedTaxId,
                            existing.createdAt(),
                            updatedAddresses);

                    return userRepository.save(updated);
                });
    }

    @Override
    public boolean delete(UUID id) {
        Objects.requireNonNull(id, "id must not be null");
        return userRepository.deleteById(id);
    }

    @Override
    public List<User> list(String filter, String sortedBy) {
        return userListQueryOrchestrator.apply(userRepository.findAll(), filter, sortedBy);
    }

    @Override
    public Optional<User> login(String taxId, String password) {
        Objects.requireNonNull(password, "password must not be null");
        String normalizedTaxId = taxIdValidator.normalizeAndValidate(taxId);

        return userRepository.findByTaxId(normalizedTaxId)
                .filter(user -> user.password() != null)
                .filter(user -> cryptoService.decrypt(user.password()).equals(password));
    }

    private List<Address> copyAddresses(List<Address> addresses) {
        return addresses == null ? List.of() : addresses.stream().map(Address::copy).toList();
    }
}

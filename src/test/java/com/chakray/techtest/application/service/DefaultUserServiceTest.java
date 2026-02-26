package com.chakray.techtest.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.chakray.techtest.application.query.UserListQueryOrchestrator;
import com.chakray.techtest.application.validation.PhoneValidator;
import com.chakray.techtest.application.validation.TaxIdValidator;
import com.chakray.techtest.domain.exception.DuplicateTaxIdException;
import com.chakray.techtest.domain.exception.InvalidPhoneException;
import com.chakray.techtest.domain.exception.InvalidTaxIdException;
import com.chakray.techtest.domain.model.User;
import com.chakray.techtest.domain.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CryptoService cryptoService;

    @Mock
    private TimeProvider timeProvider;

    @Mock
    private UserListQueryOrchestrator userListQueryOrchestrator;

    private DefaultUserService service;

    @BeforeEach
    void setUp() {
        service = new DefaultUserService(
                userRepository,
                new PhoneValidator(),
                new TaxIdValidator(),
                cryptoService,
                timeProvider,
                userListQueryOrchestrator);
    }

    @Test
    void shouldEnforceUniqueTaxIdRuleOnCreate() {
        CreateUserCommand command = new CreateUserCommand(
                "Ana",
                "ana@example.com",
                "Pass1234!",
                "5512345678",
                "  mopa800101ab1  ");

        when(userRepository.existsByTaxId("MOPA800101AB1")).thenReturn(true);

        assertThrows(DuplicateTaxIdException.class, () -> service.create(command));

        verify(userRepository).existsByTaxId("MOPA800101AB1");
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(cryptoService, timeProvider);
    }

    @Test
    void shouldIntegratePhoneRfcCryptoAndCreatedAtOnCreate() {
        CreateUserCommand command = new CreateUserCommand(
                "Ana",
                "ana@example.com",
                "Pass1234!",
                "+52 (55) 1234-5678",
                "  mopa800101ab1  ");

        when(userRepository.existsByTaxId("MOPA800101AB1")).thenReturn(false);
        when(cryptoService.encrypt("Pass1234!")).thenReturn("ENC_PASSWORD");
        when(timeProvider.nowFormatted()).thenReturn("15-01-2024 11:05");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User created = service.create(command);

        ArgumentCaptor<User> savedUserCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUserCaptor.capture());
        User saved = savedUserCaptor.getValue();

        assertNotNull(created.id());
        assertEquals("MOPA800101AB1", saved.taxId());
        assertEquals("+525512345678", saved.phone());
        assertEquals("ENC_PASSWORD", saved.password());
        assertEquals("15-01-2024 11:05", saved.createdAt());
        assertEquals(List.of(), saved.addresses());

        assertEquals(saved.taxId(), created.taxId());
        assertEquals(saved.phone(), created.phone());
        assertEquals(saved.password(), created.password());
        assertEquals(saved.createdAt(), created.createdAt());

        verify(userRepository).existsByTaxId("MOPA800101AB1");
        verify(cryptoService).encrypt("Pass1234!");
        verify(timeProvider).nowFormatted();
    }

    @Test
    void shouldUsePhoneValidatorInCreateFlow() {
        CreateUserCommand command = new CreateUserCommand(
                "Ana",
                "ana@example.com",
                "Pass1234!",
                "invalid-phone",
                "MOPA800101AB1");

        when(userRepository.existsByTaxId("MOPA800101AB1")).thenReturn(false);

        assertThrows(InvalidPhoneException.class, () -> service.create(command));

        verify(userRepository).existsByTaxId("MOPA800101AB1");
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(cryptoService, timeProvider);
    }

    @Test
    void shouldUseTaxIdValidatorInCreateFlowBeforeRepositoryLookup() {
        CreateUserCommand command = new CreateUserCommand(
                "Ana",
                "ana@example.com",
                "Pass1234!",
                "5512345678",
                "invalid");

        assertThrows(InvalidTaxIdException.class, () -> service.create(command));

        verify(userRepository, never()).existsByTaxId(anyString());
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(cryptoService, timeProvider);
    }

    @Test
    void shouldUseCryptoDuringLoginValidation() {
        User storedUser = new User(
                java.util.UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
                "Ana",
                "ana@example.com",
                "ENC_PASSWORD",
                "5512345678",
                "MOPA800101AB1",
                "15-01-2024 11:05",
                List.of());

        when(userRepository.findByTaxId("MOPA800101AB1")).thenReturn(Optional.of(storedUser));
        when(cryptoService.decrypt("ENC_PASSWORD")).thenReturn("Pass1234!");

        Optional<User> result = service.login("  mopa800101ab1  ", "Pass1234!");

        assertTrue(result.isPresent());
        assertEquals("MOPA800101AB1", result.orElseThrow().taxId());
        verify(userRepository).findByTaxId("MOPA800101AB1");
        verify(cryptoService).decrypt("ENC_PASSWORD");
    }
}

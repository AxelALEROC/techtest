package com.chakray.techtest.application.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.chakray.techtest.domain.exception.InvalidTaxIdException;
import org.junit.jupiter.api.Test;

class TaxIdValidatorTest {

    private final TaxIdValidator validator = new TaxIdValidator();

    @Test
    void shouldTrimAndUppercaseBeforeValidation() {
        String normalized = validator.normalizeAndValidate("  mopa800101ab1  ");

        assertEquals("MOPA800101AB1", normalized);
    }

    @Test
    void shouldAcceptFourLetterPrefix() {
        String normalized = validator.normalizeAndValidate("GODE561231GR8");

        assertEquals("GODE561231GR8", normalized);
    }

    @Test
    void shouldAcceptThreeLetterPrefix() {
        String normalized = validator.normalizeAndValidate("ABC0102031A2");

        assertEquals("ABC0102031A2", normalized);
    }

    @Test
    void shouldRejectWhenLengthIsInvalid() {
        assertThrows(InvalidTaxIdException.class, () -> validator.normalizeAndValidate("ABC123"));
    }

    @Test
    void shouldRejectInvalidPrefixCharacters() {
        assertThrows(InvalidTaxIdException.class, () -> validator.normalizeAndValidate("AB_0102031A2"));
    }
}

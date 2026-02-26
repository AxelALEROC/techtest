package com.chakray.techtest.application.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.chakray.techtest.domain.exception.InvalidPhoneException;
import org.junit.jupiter.api.Test;

class PhoneValidatorTest {

    private final PhoneValidator validator = new PhoneValidator();

    @Test
    void shouldAcceptTenDigits() {
        String normalized = validator.normalizeAndValidate("5512345678");

        assertEquals("5512345678", normalized);
    }

    @Test
    void shouldNormalizeSpacesAndDashes() {
        String normalized = validator.normalizeAndValidate("+52 55-1234-5678");

        assertEquals("+525512345678", normalized);
    }

    @Test
    void shouldNormalizeParenthesesBeforeValidation() {
        String normalized = validator.normalizeAndValidate("+52 (55) 1234-5678");

        assertEquals("+525512345678", normalized);
    }

    @Test
    void shouldRejectInvalidLength() {
        assertThrows(InvalidPhoneException.class, () -> validator.normalizeAndValidate("12345"));
    }

    @Test
    void shouldRejectNonNumericCharacters() {
        assertThrows(InvalidPhoneException.class, () -> validator.normalizeAndValidate("55AB345678"));
    }

    @Test
    void shouldRejectWhenPlusSignIsNotLeadingAfterNormalization() {
        assertThrows(InvalidPhoneException.class, () -> validator.normalizeAndValidate("55+12345678"));
    }
}

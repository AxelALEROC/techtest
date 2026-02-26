package com.chakray.techtest.application.validation;

import com.chakray.techtest.domain.exception.InvalidTaxIdException;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class TaxIdValidator {

    private static final Pattern RFC_PATTERN =
            Pattern.compile("^[A-Z&Ñ]{3,4}\\d{6}[A-Z0-9]{3}$");

    public String normalizeAndValidate(String rawTaxId) {
        String normalized = normalize(rawTaxId);
        if (!RFC_PATTERN.matcher(normalized).matches()) {
            throw new InvalidTaxIdException(rawTaxId);
        }
        return normalized;
    }

    public String normalize(String rawTaxId) {
        Objects.requireNonNull(rawTaxId, "taxId must not be null");
        return rawTaxId.trim().toUpperCase(Locale.ROOT);
    }
}

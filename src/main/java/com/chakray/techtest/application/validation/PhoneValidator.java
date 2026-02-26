package com.chakray.techtest.application.validation;

import com.chakray.techtest.domain.exception.InvalidPhoneException;
import java.util.Objects;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class PhoneValidator {

    // AndresFormat assumption (TASK 6): 10 digits, optionally prefixed with +countryCode (1-3 digits).
    private static final Pattern ANDRES_FORMAT_PATTERN = Pattern.compile("^(\\+\\d{1,3})?\\d{10}$");

    public String normalizeAndValidate(String rawPhone) {
        String normalized = normalize(rawPhone);
        if (!ANDRES_FORMAT_PATTERN.matcher(normalized).matches()) {
            throw new InvalidPhoneException(rawPhone);
        }
        return normalized;
    }

    public String normalize(String rawPhone) {
        Objects.requireNonNull(rawPhone, "phone must not be null");
        return rawPhone
                .trim()
                .replace(" ", "")
                .replace("-", "")
                .replace("(", "")
                .replace(")", "");
    }
}

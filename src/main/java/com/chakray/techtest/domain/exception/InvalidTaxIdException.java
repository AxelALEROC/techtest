package com.chakray.techtest.domain.exception;

public class InvalidTaxIdException extends RuntimeException {

    public InvalidTaxIdException(String taxId) {
        super("Invalid taxId format: " + taxId);
    }
}

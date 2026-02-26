package com.chakray.techtest.domain.exception;

public class DuplicateTaxIdException extends RuntimeException {

    public DuplicateTaxIdException(String taxId) {
        super("User with taxId already exists: " + taxId);
    }
}

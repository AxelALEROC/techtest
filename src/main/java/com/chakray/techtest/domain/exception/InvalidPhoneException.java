package com.chakray.techtest.domain.exception;

public class InvalidPhoneException extends RuntimeException {

    public InvalidPhoneException(String phone) {
        super("Invalid phone format: " + phone);
    }
}

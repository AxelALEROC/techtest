package com.chakray.techtest.domain.exception;

public class InvalidFilterFieldException extends RuntimeException {

    public InvalidFilterFieldException(String field) {
        super("Invalid filter field: " + field);
    }
}

package com.chakray.techtest.domain.exception;

public class InvalidFilterOperatorException extends RuntimeException {

    public InvalidFilterOperatorException(String operator) {
        super("Invalid filter operator: " + operator);
    }
}

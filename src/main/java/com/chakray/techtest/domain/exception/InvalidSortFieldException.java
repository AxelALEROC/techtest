package com.chakray.techtest.domain.exception;

public class InvalidSortFieldException extends RuntimeException {

    public InvalidSortFieldException(String sortedBy) {
        super("Invalid sortedBy field: " + sortedBy);
    }
}

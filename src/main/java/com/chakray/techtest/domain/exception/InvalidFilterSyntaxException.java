package com.chakray.techtest.domain.exception;

public class InvalidFilterSyntaxException extends RuntimeException {

    public InvalidFilterSyntaxException(String filter) {
        super("Invalid filter syntax. Expected 'field+op+value'. Received: " + String.valueOf(filter));
    }
}

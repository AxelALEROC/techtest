package com.chakray.techtest.presentation.exception;

import com.chakray.techtest.domain.exception.DuplicateTaxIdException;
import com.chakray.techtest.domain.exception.InvalidCredentialsException;
import com.chakray.techtest.domain.exception.InvalidFilterFieldException;
import com.chakray.techtest.domain.exception.InvalidFilterOperatorException;
import com.chakray.techtest.domain.exception.InvalidFilterSyntaxException;
import com.chakray.techtest.domain.exception.InvalidPhoneException;
import com.chakray.techtest.domain.exception.InvalidSortFieldException;
import com.chakray.techtest.domain.exception.InvalidTaxIdException;
import com.chakray.techtest.domain.exception.UserNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({
            InvalidPhoneException.class,
            InvalidTaxIdException.class,
            InvalidFilterFieldException.class,
            InvalidFilterOperatorException.class,
            InvalidFilterSyntaxException.class,
            InvalidSortFieldException.class,
            IllegalArgumentException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex, request);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(InvalidCredentialsException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, ex, request);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(UserNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex, request);
    }

    @ExceptionHandler(DuplicateTaxIdException.class)
    public ResponseEntity<ErrorResponse> handleConflict(DuplicateTaxIdException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex, request);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, RuntimeException ex, HttpServletRequest request) {
        ErrorResponse body = new ErrorResponse(
                OffsetDateTime.now().toString(),
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}

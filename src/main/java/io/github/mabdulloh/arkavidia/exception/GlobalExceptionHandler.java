package io.github.mabdulloh.arkavidia.exception;

import io.github.mabdulloh.arkavidia.dto.ErrorRes;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    private static final String INVALID_DOMAIN = "INVALID_DOMAIN";
    private static final String EMAIL_ALREADY_EXISTS = "EMAIL_ALREADY_EXISTS";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRes> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .orElse("Input tidak valid");

        return ResponseEntity.badRequest()
                .body(new ErrorRes(VALIDATION_ERROR, message));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorRes> handleInvalidDomain(IllegalArgumentException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorRes(INVALID_DOMAIN, ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorRes> handleDuplicateEmail(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorRes(EMAIL_ALREADY_EXISTS, ex.getMessage()));
    }
}

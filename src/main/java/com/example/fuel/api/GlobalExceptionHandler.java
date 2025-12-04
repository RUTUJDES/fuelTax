package com.example.fuel.api;

import com.example.fuel.exception.BusinessValidationException;
import com.example.fuel.exception.JurisdictionNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(JurisdictionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleJurisdictionNotFound(JurisdictionNotFoundException ex){
        log.warn("Jurisdiction not found:{}",ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.builder()
                        .error(ex.getMessage())
                        .timestamp(Instant.now())
                        .build());

    }
    @ExceptionHandler(BusinessValidationException.class)
    public ResponseEntity<ErrorResponse> handleBusinessValidation(BusinessValidationException ex) {
        log.warn("Business validation error:{}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder()
                        .error(ex.getMessage())
                        .timestamp(Instant.now())
                        .build());
    }
    @ExceptionHandler({methodArgumentNotValidException.class, constraintViolationException.class})
    public ResponseEntity<ErrorResponse> handleValidException(Exception ex) {
        log.warn("Validation error:{}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder()
                        .error("Invalid request:" + ex.getMessage())
                        .timestamp(Instant.now())
                        .build());
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.builder()
                        .error("Internal server error")
                        .timestamp(Instant.now())
                        .build());
    }
}

package com.example.fuel.exception;

public class JurisdictionNotFoundException extends RuntimeException {
    public JurisdictionNotFoundException(String message) {
        super(message);
    }
}

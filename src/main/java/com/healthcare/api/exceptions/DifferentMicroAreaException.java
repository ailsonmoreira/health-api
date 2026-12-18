package com.healthcare.api.exceptions;

public class DifferentMicroAreaException extends RuntimeException {
    public DifferentMicroAreaException(String message) {
        super(message);
    }
}

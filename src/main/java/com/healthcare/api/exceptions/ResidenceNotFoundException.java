package com.healthcare.api.exceptions;

public class ResidenceNotFoundException extends RuntimeException {
    public ResidenceNotFoundException(Long id) {
        super("Residence with id " + id + " not found.");
    }
}

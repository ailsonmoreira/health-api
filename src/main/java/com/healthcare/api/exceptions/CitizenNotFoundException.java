package com.healthcare.api.exceptions;

public class CitizenNotFoundException extends RuntimeException{
    public CitizenNotFoundException(Long id) {
        super("Citizen with id " + id + " not found.");
    }
}

package com.example.wbse.exception;

import java.util.UUID;

public class SalonNotFoundException extends RuntimeException {

    public SalonNotFoundException(UUID id) {
        super("Salon with id " + id + " was not found");
    }
}

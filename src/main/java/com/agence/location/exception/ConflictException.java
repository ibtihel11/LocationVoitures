package com.agence.location.exception;

/** Conflit de données (unicité, chevauchement...). Renvoyée en HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}

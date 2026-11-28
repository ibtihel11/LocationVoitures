package com.agence.location.exception;

/** Violation d'une règle de gestion (R1 à R10). Renvoyée en HTTP 422. */
public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

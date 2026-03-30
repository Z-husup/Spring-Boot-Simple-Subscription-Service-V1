package com.example.springsimplesubscriptionservicev1.domain.exception;

public class ValidationException extends DomainException {
    public ValidationException(String message) {
        super(message);
    }
}

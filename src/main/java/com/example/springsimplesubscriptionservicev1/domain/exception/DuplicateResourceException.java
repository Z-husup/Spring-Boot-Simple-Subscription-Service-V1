package com.example.springsimplesubscriptionservicev1.domain.exception;

public class DuplicateResourceException extends BusinessRuleException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}

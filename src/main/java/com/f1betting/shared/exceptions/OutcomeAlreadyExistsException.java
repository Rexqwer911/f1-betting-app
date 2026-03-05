package com.f1betting.shared.exceptions;

public class OutcomeAlreadyExistsException extends RuntimeException {
    public OutcomeAlreadyExistsException(String message) {
        super(message);
    }
}


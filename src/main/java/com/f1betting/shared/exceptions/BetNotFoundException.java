package com.f1betting.shared.exceptions;

public class BetNotFoundException extends RuntimeException {
    public BetNotFoundException(String message) {
        super(message);
    }
}


package com.f1betting.shared.exceptions;

public class SessionAlreadyClosedException extends RuntimeException {
    public SessionAlreadyClosedException(String message) {
        super(message);
    }
}


package com.voting.app.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("A voter with email '" + email + "' already exists");
    }
}


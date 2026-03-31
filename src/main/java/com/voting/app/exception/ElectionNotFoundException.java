package com.voting.app.exception;

public class ElectionNotFoundException extends RuntimeException {
    public ElectionNotFoundException(String id) {
        super("Election not found with id: " + id);
    }
}


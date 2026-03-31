package com.voting.app.exception;

public class VoterNotFoundException extends RuntimeException {
    public VoterNotFoundException(String id) {
        super("Voter not found with id: " + id);
    }
}


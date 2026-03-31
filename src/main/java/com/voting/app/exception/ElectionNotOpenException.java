package com.voting.app.exception;

public class ElectionNotOpenException extends RuntimeException {
    public ElectionNotOpenException(String electionId) {
        super("Election " + electionId + " is not open for voting");
    }
}


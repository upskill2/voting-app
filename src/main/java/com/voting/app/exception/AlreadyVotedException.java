package com.voting.app.exception;

public class AlreadyVotedException extends RuntimeException {
    public AlreadyVotedException(String voterId, String electionId) {
        super("Voter " + voterId + " has already voted in election " + electionId);
    }
}


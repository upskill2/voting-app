package com.voting.app.exception;

public class VoterBlockedException extends RuntimeException {
    public VoterBlockedException(String id) {
        super("Voter is blocked and cannot vote. Voter id: " + id);
    }
}


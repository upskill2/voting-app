package com.voting.app.exception;

public class CandidateNotFoundException extends RuntimeException {
    public CandidateNotFoundException(String candidateId) {
        super("Candidate not found with id: " + candidateId);
    }
}


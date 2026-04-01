package com.voting.app.service;

import com.voting.app.domain.VoteType;
import com.voting.app.dto.response.VoteResponse;

public interface VoteService {

    VoteResponse castVote(String electionId, String voterId, String candidateId, VoteType voteType);
}


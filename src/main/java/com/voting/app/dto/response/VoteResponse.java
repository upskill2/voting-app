package com.voting.app.dto.response;

import com.voting.app.domain.VoteType;
import lombok.Builder;

@Builder
public record VoteResponse(
        String electionId,
        String candidateId,
        VoteType voteType,
        String voterId
) {}

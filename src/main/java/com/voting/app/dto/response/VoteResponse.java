package com.voting.app.dto.response;

import com.voting.app.domain.VoteType;
import lombok.Builder;

@Builder
public record VoteResponse(
        String electionId,
        VoteType voteType,
        String voterId
) {}

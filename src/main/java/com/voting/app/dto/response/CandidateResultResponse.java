package com.voting.app.dto.response;

import com.voting.app.domain.VoteType;
import lombok.Builder;

import java.util.Map;

@Builder
public record CandidateResultResponse(
        String candidateId,
        Map<VoteType, Long> votes,
        long totalVotes
) {}


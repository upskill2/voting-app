package com.voting.app.dto.response;

import com.voting.app.domain.VoteType;
import lombok.Builder;

import java.util.Map;

@Builder
public record ElectionResultsResponse(
        String electionId,
        String electionName,
        long totalVotes,
        Map<VoteType, Long> results
) {}

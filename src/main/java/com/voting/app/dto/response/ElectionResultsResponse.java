package com.voting.app.dto.response;

import lombok.Builder;

import java.util.List;

@Builder
public record ElectionResultsResponse(
        String electionId,
        String electionName,
        long totalVotes,
        List<CandidateResultResponse> candidateResults
) {}

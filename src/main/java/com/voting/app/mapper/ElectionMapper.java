package com.voting.app.mapper;

import com.voting.app.domain.Election;
import com.voting.app.dto.response.ElectionResponse;
import com.voting.app.dto.response.ElectionSummaryResponse;
import org.springframework.stereotype.Component;

@Component
public class ElectionMapper {

    public ElectionResponse toResponse(Election election) {
        return ElectionResponse.builder()
                .id(election.getId())
                .name(election.getName())
                .status(election.getStatus())
                .candidateIds(election.getCandidateIds())
                .build();
    }

    public ElectionSummaryResponse toSummaryResponse(Election election, String voterId) {
        return ElectionSummaryResponse.builder()
                .id(election.getId())
                .name(election.getName())
                .status(election.getStatus())
                .hasVoted(election.hasVoted(voterId))
                .build();
    }
}

package com.voting.app.mapper;

import com.voting.app.domain.Candidate;
import com.voting.app.dto.response.CandidateResponse;
import org.springframework.stereotype.Component;

@Component
public class CandidateMapper {

    public CandidateResponse toResponse(Candidate candidate) {
        return CandidateResponse.builder()
                .id(candidate.getId())
                .name(candidate.getName())
                .description(candidate.getDescription())
                .build();
    }
}


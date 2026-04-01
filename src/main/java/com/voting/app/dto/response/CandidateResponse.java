package com.voting.app.dto.response;

import lombok.Builder;

@Builder
public record CandidateResponse(
        String id,
        String name,
        String description
) {}


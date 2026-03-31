package com.voting.app.dto.response;

import lombok.Builder;

@Builder
public record VoterResponse(
        String id,
        String firstName,
        String lastName,
        String email,
        boolean blocked
) {}

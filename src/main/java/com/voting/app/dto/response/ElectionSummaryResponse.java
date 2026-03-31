package com.voting.app.dto.response;

import com.voting.app.domain.ElectionStatus;
import lombok.Builder;

@Builder
public record ElectionSummaryResponse(
        String id,
        String name,
        ElectionStatus status,
        Boolean hasVoted
) {}

package com.voting.app.dto.response;

import com.voting.app.domain.ElectionStatus;
import lombok.Builder;

import java.util.List;

@Builder
public record ElectionResponse(
        String id,
        String name,
        ElectionStatus status,
        List<String> candidateIds
) {}



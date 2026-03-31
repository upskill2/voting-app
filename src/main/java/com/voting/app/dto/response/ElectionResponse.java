package com.voting.app.dto.response;

import com.voting.app.domain.ElectionStatus;
import lombok.Builder;

@Builder
public record ElectionResponse(
        String id,
        String name,
        ElectionStatus status
) {}

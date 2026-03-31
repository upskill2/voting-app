package com.voting.app.dto.request;

import com.voting.app.domain.ElectionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateElectionRequest(
        @NotBlank String name,
        @NotNull ElectionStatus status
) {}


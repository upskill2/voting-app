package com.voting.app.dto.request;

import com.voting.app.domain.ElectionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateElectionRequest(
        @NotBlank String name,
        @NotNull ElectionStatus status,
        List<String> candidateIds
) {}


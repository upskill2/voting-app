package com.voting.app.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateCandidateRequest(
        @NotBlank String name,
        String description
) {}


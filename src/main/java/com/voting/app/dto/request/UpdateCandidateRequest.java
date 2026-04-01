package com.voting.app.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateCandidateRequest(
        @NotBlank String name,
        String description
) {}


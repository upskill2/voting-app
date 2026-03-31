package com.voting.app.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AddCandidateRequest(
        @NotBlank String name
) {}


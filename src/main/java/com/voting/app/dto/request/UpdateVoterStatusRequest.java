package com.voting.app.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateVoterStatusRequest(
        @NotNull Boolean blocked
) {}


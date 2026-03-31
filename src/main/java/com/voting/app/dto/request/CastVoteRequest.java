package com.voting.app.dto.request;

import com.voting.app.domain.VoteType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CastVoteRequest(
        @NotBlank String voterId,
        @NotNull VoteType voteType
) {}

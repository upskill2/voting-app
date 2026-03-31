package com.voting.app.controller;

import com.voting.app.dto.request.CastVoteRequest;
import com.voting.app.dto.request.PageableRequest;
import com.voting.app.dto.response.ElectionSummaryResponse;
import com.voting.app.dto.response.VoteResponse;
import com.voting.app.service.ElectionService;
import com.voting.app.service.VoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/voter")
@Validated
@RequiredArgsConstructor
@Tag(name = "Voter", description = "Voter-facing APIs for viewing elections and casting votes")
public class VoterController {

    private final ElectionService electionService;
    private final VoteService voteService;

    @GetMapping("/elections")
    @Operation(summary = "List all elections with voted status for the given voter")
    public Page<ElectionSummaryResponse> getElections(
            @ParameterObject @Valid PageableRequest pageableRequest,
            @NotBlank @RequestParam String voterId) {
        return electionService.getElectionsForVoter(voterId, pageableRequest.toPageable());
    }

    @PostMapping("/elections/{id}/vote")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cast a vote in an election")
    public VoteResponse castVote(@PathVariable String id,
                                 @Valid @RequestBody CastVoteRequest request) {
        return voteService.castVote(id, request);
    }
}


package com.voting.app.controller;

import com.voting.app.dto.request.CastVoteRequest;
import com.voting.app.dto.request.CreateVoterRequest;
import com.voting.app.dto.request.PageableRequest;
import com.voting.app.dto.request.UpdateVoterStatusRequest;
import com.voting.app.dto.response.ElectionSummaryResponse;
import com.voting.app.dto.response.VoteResponse;
import com.voting.app.dto.response.VoterResponse;
import com.voting.app.service.ElectionService;
import com.voting.app.service.VoteService;
import com.voting.app.service.VoterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/voters")
@Validated
@RequiredArgsConstructor
@Tag(name = "Voters", description = "Voter management and voter-facing election APIs")
public class VoterController {

    private final ElectionService electionService;
    private final VoteService voteService;
    private final VoterService voterService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a new voter")
    public VoterResponse createVoter(@Valid @RequestBody CreateVoterRequest request) {
        return voterService.createVoter(request);
    }

    @GetMapping
    @Operation(summary = "List all voters (paginated)")
    public Page<VoterResponse> getVoters(@ParameterObject @Valid PageableRequest pageableRequest) {
        return voterService.getVoters(pageableRequest.toPageable());
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update voter status (block / unblock)")
    public VoterResponse updateVoterStatus(@PathVariable String id,
                                           @Valid @RequestBody UpdateVoterStatusRequest request) {
        return request.blocked() ? voterService.blockVoter(id) : voterService.unblockVoter(id);
    }

    @GetMapping("/{voterId}/elections")
    @Operation(summary = "List all elections with voted status for the given voter")
    public Page<ElectionSummaryResponse> getElections(
            @PathVariable String voterId,
            @ParameterObject @Valid PageableRequest pageableRequest) {
        return electionService.getElectionsForVoter(voterId, pageableRequest.toPageable());
    }

    @GetMapping("/{voterId}/elections/search")
    @Operation(summary = "Search elections by name (partial match)")
    public Page<ElectionSummaryResponse> searchElections(
            @PathVariable String voterId,
            @RequestParam String name,
            @ParameterObject @Valid PageableRequest pageableRequest) {
        return electionService.searchElections(name, voterId, pageableRequest.toPageable());
    }

    @PostMapping("/{voterId}/votes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cast a vote for a candidate in an election")
    public VoteResponse castVote(@PathVariable String voterId,
                                 @Valid @RequestBody CastVoteRequest request) {
        return voteService.castVote(request.electionId(), voterId, request.candidateId(), request.voteType());
    }
}

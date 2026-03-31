package com.voting.app.controller;

import com.voting.app.dto.request.CreateElectionRequest;
import com.voting.app.dto.request.CreateVoterRequest;
import com.voting.app.dto.request.PageableRequest;
import com.voting.app.dto.request.UpdateElectionRequest;
import com.voting.app.dto.response.ElectionResponse;
import com.voting.app.dto.response.ElectionResultsResponse;
import com.voting.app.dto.response.VoterResponse;
import com.voting.app.service.ElectionService;
import com.voting.app.service.VoterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@Validated
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Administration APIs for voter and election management")
public class AdminController {

    private final VoterService voterService;
    private final ElectionService electionService;

    // ── Voter Management ──────────────────────────────────────────────────────

    @PostMapping("/voters")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a new voter")
    public VoterResponse createVoter(@Valid @RequestBody CreateVoterRequest request) {
        return voterService.createVoter(request);
    }

    @GetMapping("/voters")
    @Operation(summary = "List all voters (paginated)")
    public Page<VoterResponse> getVoters(@ParameterObject @Valid PageableRequest pageableRequest) {
        return voterService.getVoters(pageableRequest.toPageable());
    }

    @PatchMapping("/voters/{id}/block")
    @Operation(summary = "Block a voter")
    public VoterResponse blockVoter(@PathVariable String id) {
        return voterService.blockVoter(id);
    }

    @PatchMapping("/voters/{id}/unblock")
    @Operation(summary = "Unblock a voter")
    public VoterResponse unblockVoter(@PathVariable String id) {
        return voterService.unblockVoter(id);
    }

    // ── Election Management ───────────────────────────────────────────────────

    @PostMapping("/elections")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new election")
    public ElectionResponse createElection(@Valid @RequestBody CreateElectionRequest request) {
        return electionService.createElection(request);
    }

    @GetMapping("/elections")
    @Operation(summary = "List all elections (paginated)")
    public Page<ElectionResponse> getElections(@ParameterObject @Valid PageableRequest pageableRequest) {
        return electionService.getElections(pageableRequest.toPageable());
    }

    @PutMapping("/elections/{id}")
    @Operation(summary = "Update election name and status")
    public ElectionResponse updateElection(@PathVariable String id,
                                           @Valid @RequestBody UpdateElectionRequest request) {
        return electionService.updateElection(id, request);
    }

    @DeleteMapping("/elections/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an election")
    public void deleteElection(@PathVariable String id) {
        electionService.deleteElection(id);
    }

    @GetMapping("/elections/{id}/results")
    @Operation(summary = "Get vote tally for an election")
    public ElectionResultsResponse getResults(@PathVariable String id) {
        return electionService.getResults(id);
    }
}

package com.voting.app.controller;

import com.voting.app.dto.request.CreateElectionRequest;
import com.voting.app.dto.request.PageableRequest;
import com.voting.app.dto.request.UpdateElectionRequest;
import com.voting.app.dto.response.CandidateResponse;
import com.voting.app.dto.response.ElectionResponse;
import com.voting.app.dto.response.ElectionResultsResponse;
import com.voting.app.dto.response.ElectionSummaryResponse;
import com.voting.app.service.ElectionService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/elections")
@Validated
@RequiredArgsConstructor
@Tag(name = "Elections", description = "Admin APIs for election management")
public class ElectionController {

    private final ElectionService electionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new election")
    public ElectionResponse createElection(@Valid @RequestBody CreateElectionRequest request) {
        return electionService.createElection(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update election name and status")
    public ElectionResponse updateElection(@PathVariable String id,
                                           @Valid @RequestBody UpdateElectionRequest request) {
        return electionService.updateElection(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an election")
    public void deleteElection(@PathVariable String id) {
        electionService.deleteElection(id);
    }

    @GetMapping("/{id}/results")
    @Operation(summary = "Get vote tally for an election")
    public ElectionResultsResponse getResults(@PathVariable String id) {
        return electionService.getResults(id);
    }

    @GetMapping("/search")
    @Operation(summary = "Search elections by name (partial match). Optionally pass voterId to include hasVoted flag.")
    public Page<ElectionSummaryResponse> searchElections(
            @RequestParam String name,
            @RequestParam(required = false) String voterId,
            @ParameterObject @Valid PageableRequest pageableRequest) {
        return electionService.searchElections(name, voterId, pageableRequest.toPageable());
    }

    @GetMapping("/{electionId}/candidates")
    @Operation(summary = "List candidates for an election (paginated)")
    public Page<CandidateResponse> getCandidates(@PathVariable String electionId,
                                                  @ParameterObject @Valid PageableRequest pageableRequest) {
        return electionService.getCandidatesForElection(electionId, pageableRequest.toPageable());
    }
}


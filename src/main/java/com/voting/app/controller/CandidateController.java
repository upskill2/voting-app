package com.voting.app.controller;

import com.voting.app.dto.request.CreateCandidateRequest;
import com.voting.app.dto.request.PageableRequest;
import com.voting.app.dto.request.UpdateCandidateRequest;
import com.voting.app.dto.response.CandidateResponse;
import com.voting.app.service.CandidateService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/candidates")
@Validated
@RequiredArgsConstructor
@Tag(name = "Candidates", description = "Candidate management APIs")
public class CandidateController {

    private final CandidateService candidateService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new candidate")
    public CandidateResponse createCandidate(@Valid @RequestBody CreateCandidateRequest request) {
        return candidateService.createCandidate(request);
    }

    @GetMapping
    @Operation(summary = "List all candidates (paginated)")
    public Page<CandidateResponse> getCandidates(@ParameterObject @Valid PageableRequest pageableRequest) {
        return candidateService.getCandidates(pageableRequest.toPageable());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a candidate")
    public CandidateResponse updateCandidate(@PathVariable String id,
                                             @Valid @RequestBody UpdateCandidateRequest request) {
        return candidateService.updateCandidate(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a candidate")
    public void deleteCandidate(@PathVariable String id) {
        candidateService.deleteCandidate(id);
    }
}


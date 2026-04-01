package com.voting.app.service;

import com.voting.app.dto.request.CreateElectionRequest;
import com.voting.app.dto.request.UpdateElectionRequest;
import com.voting.app.dto.response.CandidateResponse;
import com.voting.app.dto.response.ElectionResponse;
import com.voting.app.dto.response.ElectionResultsResponse;
import com.voting.app.dto.response.ElectionSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ElectionService {

    ElectionResponse createElection(CreateElectionRequest request);

    ElectionResponse updateElection(String id, UpdateElectionRequest request);

    void deleteElection(String id);

    ElectionResultsResponse getResults(String electionId);

    Page<ElectionSummaryResponse> getElectionsForVoter(String voterId, Pageable pageable);

    Page<ElectionSummaryResponse> searchElections(String name, @jakarta.annotation.Nullable String voterId, Pageable pageable);


    Page<CandidateResponse> getCandidatesForElection(String electionId, Pageable pageable);
}

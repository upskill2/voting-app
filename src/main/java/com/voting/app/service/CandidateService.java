package com.voting.app.service;

import com.voting.app.dto.request.CreateCandidateRequest;
import com.voting.app.dto.request.UpdateCandidateRequest;
import com.voting.app.dto.response.CandidateResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CandidateService {

    CandidateResponse createCandidate(CreateCandidateRequest request);

    Page<CandidateResponse> getCandidates(Pageable pageable);

    CandidateResponse updateCandidate(String id, UpdateCandidateRequest request);

    void deleteCandidate(String id);
}


package com.voting.app.service;

import com.voting.app.dto.request.CreateVoterRequest;
import com.voting.app.dto.response.VoterResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VoterService {

    VoterResponse createVoter(CreateVoterRequest request);

    Page<VoterResponse> getVoters(Pageable pageable);

    VoterResponse blockVoter(String id);

    VoterResponse unblockVoter(String id);
}


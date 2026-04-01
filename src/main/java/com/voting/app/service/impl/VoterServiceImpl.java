package com.voting.app.service.impl;

import com.voting.app.cache.CacheService;
import com.voting.app.domain.Voter;
import com.voting.app.dto.request.CreateVoterRequest;
import com.voting.app.dto.response.VoterResponse;
import com.voting.app.exception.VoterNotFoundException;
import com.voting.app.mapper.VoterMapper;
import com.voting.app.repository.VoterRepository;
import com.voting.app.service.VoterService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VoterServiceImpl implements VoterService {

    private final VoterRepository voterRepository;
    private final VoterMapper voterMapper;
    private final CacheService cacheService;

    @Override
    public VoterResponse createVoter(CreateVoterRequest request) {
        Voter voter = Voter.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .build();
        return voterMapper.toResponse(voterRepository.save(voter));
    }

    @Override
    public Page<VoterResponse> getVoters(Pageable pageable) {
        String cacheKey = "voters:" + pageable;
        return cacheService.getOrFetchVoters(cacheKey,
                () -> voterRepository.findAll(pageable).map(voterMapper::toResponse));
    }

    @Override
    public VoterResponse blockVoter(String id) {
        Voter voter = findVoterById(id);
        voter.setBlocked(true);
        return voterMapper.toResponse(voterRepository.save(voter));
    }

    @Override
    public VoterResponse unblockVoter(String id) {
        Voter voter = findVoterById(id);
        voter.setBlocked(false);
        return voterMapper.toResponse(voterRepository.save(voter));
    }

    private Voter findVoterById(String id) {
        return voterRepository.findById(id)
                .orElseThrow(() -> new VoterNotFoundException(id));
    }
}


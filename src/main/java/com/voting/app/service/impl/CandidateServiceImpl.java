package com.voting.app.service.impl;

import com.voting.app.cache.CacheService;
import com.voting.app.domain.Candidate;
import com.voting.app.dto.request.CreateCandidateRequest;
import com.voting.app.dto.request.UpdateCandidateRequest;
import com.voting.app.dto.response.CandidateResponse;
import com.voting.app.exception.CandidateNotFoundException;
import com.voting.app.mapper.CandidateMapper;
import com.voting.app.repository.CandidateRepository;
import com.voting.app.service.CandidateService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CandidateServiceImpl implements CandidateService {

    private final CandidateRepository candidateRepository;
    private final CandidateMapper candidateMapper;
    private final CacheService cacheService;

    @Override
    public CandidateResponse createCandidate(CreateCandidateRequest request) {
        Candidate candidate = Candidate.builder()
                .name(request.name())
                .description(request.description())
                .build();
        return candidateMapper.toResponse(candidateRepository.save(candidate));
    }

    @Override
    public Page<CandidateResponse> getCandidates(Pageable pageable) {
        String cacheKey = "candidates:" + pageable;
        return cacheService.getOrFetchCandidates(cacheKey,
                () -> candidateRepository.findAll(pageable).map(candidateMapper::toResponse));
    }

    @Override
    public CandidateResponse updateCandidate(String id, UpdateCandidateRequest request) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new CandidateNotFoundException(id));
        candidate.setName(request.name());
        candidate.setDescription(request.description());
        return candidateMapper.toResponse(candidateRepository.save(candidate));
    }

    @Override
    public void deleteCandidate(String id) {
        if (!candidateRepository.existsById(id)) {
            throw new CandidateNotFoundException(id);
        }
        candidateRepository.deleteById(id);
    }
}


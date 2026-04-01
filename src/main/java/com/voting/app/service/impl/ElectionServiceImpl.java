package com.voting.app.service.impl;

import com.voting.app.cache.CacheService;
import com.voting.app.domain.Election;
import com.voting.app.domain.ElectionCandidate;
import com.voting.app.domain.VoteType;
import com.voting.app.dto.request.CreateElectionRequest;
import com.voting.app.dto.request.UpdateElectionRequest;
import com.voting.app.dto.response.CandidateResponse;
import com.voting.app.dto.response.CandidateResultResponse;
import com.voting.app.dto.response.ElectionResponse;
import com.voting.app.dto.response.ElectionResultsResponse;
import com.voting.app.dto.response.ElectionSummaryResponse;
import com.voting.app.exception.CandidateNotFoundException;
import com.voting.app.exception.ElectionNotFoundException;
import com.voting.app.exception.VoterNotFoundException;
import com.voting.app.mapper.CandidateMapper;
import com.voting.app.mapper.ElectionMapper;
import com.voting.app.repository.CandidateRepository;
import com.voting.app.repository.ElectionRepository;
import com.voting.app.repository.VoterRepository;
import com.voting.app.service.ElectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ElectionServiceImpl implements ElectionService {

    private final ElectionRepository electionRepository;
    private final VoterRepository voterRepository;
    private final CandidateRepository candidateRepository;
    private final ElectionMapper electionMapper;
    private final CandidateMapper candidateMapper;
    private final CacheService cacheService;

    @Override
    public ElectionResponse createElection(CreateElectionRequest request) {
        Election election = Election.builder()
                .name(request.name())
                .build();
        return electionMapper.toResponse(electionRepository.save(election));
    }

    @Override
    public ElectionResponse updateElection(String id, UpdateElectionRequest request) {
        Election election = findElectionById(id);
        election.setName(request.name());
        election.setStatus(request.status());

        if (request.candidateIds() != null) {
            request.candidateIds().forEach(cid -> {
                if (!candidateRepository.existsById(cid)) throw new CandidateNotFoundException(cid);
            });
            // add new candidates (preserving their existing votes)
            List<String> current = election.getCandidateIds();
            request.candidateIds().stream()
                    .filter(cid -> !current.contains(cid))
                    .forEach(cid -> election.getCandidates()
                            .add(ElectionCandidate.builder().candidateId(cid).build()));
            // remove candidates no longer in the list
            election.getCandidates().removeIf(c -> !request.candidateIds().contains(c.getCandidateId()));
        }

        return electionMapper.toResponse(electionRepository.save(election));
    }

    @Override
    public void deleteElection(String id) {
        findElectionById(id);
        electionRepository.deleteById(id);
    }

    @Override
    public ElectionResultsResponse getResults(String electionId) {
        return cacheService.getOrFetchResults(electionId, () -> buildResults(electionId));
    }

    @Override
    public Page<ElectionSummaryResponse> getElectionsForVoter(String voterId, Pageable pageable) {
        String cacheKey = voterId + ":" + pageable;
        return cacheService.getOrFetchElections(cacheKey, () -> fetchElectionsForVoter(voterId, pageable));
    }

    @Override
    public Page<ElectionSummaryResponse> searchElections(String name, String voterId, Pageable pageable) {
        if (voterId != null && !voterRepository.existsById(voterId)) {
            throw new VoterNotFoundException(voterId);
        }
        String resolvedVoterId = voterId != null ? voterId : "";
        Page<Election> page = electionRepository.findByNameContainingIgnoreCase(name, pageable);
        List<ElectionSummaryResponse> summaries = page.getContent().stream()
                .map(election -> electionMapper.toSummaryResponse(election, resolvedVoterId))
                .toList();
        return new PageImpl<>(summaries, pageable, page.getTotalElements());
    }


    @Override
    public Page<CandidateResponse> getCandidatesForElection(String electionId, Pageable pageable) {
        Election election = findElectionById(electionId);
        List<CandidateResponse> candidates = candidateRepository.findAllById(election.getCandidateIds())
                .stream()
                .map(candidateMapper::toResponse)
                .toList();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), candidates.size());
        List<CandidateResponse> slice = start >= candidates.size() ? List.of() : candidates.subList(start, end);
        return new PageImpl<>(slice, pageable, candidates.size());
    }

    private ElectionResultsResponse buildResults(String electionId) {
        Election election = findElectionById(electionId);

        List<CandidateResultResponse> candidateResults = election.getCandidates().stream()
                .map(ec -> {
                    Map<VoteType, Long> voteCounts = new EnumMap<>(VoteType.class);
                    for (VoteType type : VoteType.values()) {
                        voteCounts.put(type, (long) ec.getVotes().getOrDefault(type, Set.of()).size());
                    }
                    return CandidateResultResponse.builder()
                            .candidateId(ec.getCandidateId())
                            .votes(voteCounts)
                            .totalVotes(ec.getTotalVoteCount())
                            .build();
                })
                .toList();

        return ElectionResultsResponse.builder()
                .electionId(election.getId())
                .electionName(election.getName())
                .totalVotes(election.getTotalVoteCount())
                .candidateResults(candidateResults)
                .build();
    }

    private Page<ElectionSummaryResponse> fetchElectionsForVoter(String voterId, Pageable pageable) {
        if (!voterRepository.existsById(voterId)) {
            throw new VoterNotFoundException(voterId);
        }
        Page<Election> page = electionRepository.findAll(pageable);
        List<ElectionSummaryResponse> summaries = page.getContent().stream()
                .map(election -> electionMapper.toSummaryResponse(election, voterId))
                .toList();
        return new PageImpl<>(summaries, pageable, page.getTotalElements());
    }

    private Election findElectionById(String id) {
        return electionRepository.findById(id)
                .orElseThrow(() -> new ElectionNotFoundException(id));
    }
}

package com.voting.app.service.impl;

import com.voting.app.domain.Election;
import com.voting.app.domain.ElectionCandidate;
import com.voting.app.domain.ElectionStatus;
import com.voting.app.domain.VoteType;
import com.voting.app.domain.Voter;
import com.voting.app.dto.response.VoteResponse;
import com.voting.app.exception.AlreadyVotedException;
import com.voting.app.exception.CandidateNotFoundException;
import com.voting.app.exception.ElectionNotFoundException;
import com.voting.app.exception.ElectionNotOpenException;
import com.voting.app.exception.VoterBlockedException;
import com.voting.app.exception.VoterNotFoundException;
import com.voting.app.repository.ElectionRepository;
import com.voting.app.repository.VoterRepository;
import com.voting.app.service.VoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class VoteServiceImpl implements VoteService {

    private final VoterRepository voterRepository;
    private final ElectionRepository electionRepository;

    @Override
    public VoteResponse castVote(String electionId, String voterId, String candidateId, VoteType voteType) {
        Voter voter = voterRepository.findById(voterId)
                .orElseThrow(() -> new VoterNotFoundException(voterId));

        if (voter.isBlocked()) {
            throw new VoterBlockedException(voter.getId());
        }

        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new ElectionNotFoundException(electionId));

        if (election.getStatus() != ElectionStatus.OPEN) {
            throw new ElectionNotOpenException(electionId);
        }

        if (election.hasVoted(voterId)) {
            throw new AlreadyVotedException(voterId, electionId);
        }

        ElectionCandidate candidate = election.getCandidates().stream()
                .filter(c -> c.getCandidateId().equals(candidateId))
                .findFirst()
                .orElseThrow(() -> new CandidateNotFoundException(candidateId));

        candidate.getVotes()
                .computeIfAbsent(voteType, _ -> new HashSet<>())
                .add(voterId);

        electionRepository.save(election);

        return VoteResponse.builder()
                .electionId(electionId)
                .candidateId(candidateId)
                .voteType(voteType)
                .voterId(voterId)
                .build();
    }
}

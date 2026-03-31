package com.voting.app.service.impl;

import com.voting.app.domain.Election;
import com.voting.app.domain.ElectionStatus;
import com.voting.app.domain.Voter;
import com.voting.app.dto.request.CastVoteRequest;
import com.voting.app.dto.response.VoteResponse;
import com.voting.app.exception.AlreadyVotedException;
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
    public VoteResponse castVote(String electionId, CastVoteRequest request) {
        Voter voter = voterRepository.findById(request.voterId())
                .orElseThrow(() -> new VoterNotFoundException(request.voterId()));

        if (voter.isBlocked()) {
            throw new VoterBlockedException(voter.getId());
        }

        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new ElectionNotFoundException(electionId));

        if (election.getStatus() != ElectionStatus.OPEN) {
            throw new ElectionNotOpenException(electionId);
        }

        if (election.getVotedUserIds().contains(request.voterId())) {
            throw new AlreadyVotedException(request.voterId(), electionId);
        }

        election.getVotes()
                .computeIfAbsent(request.voteType(), k -> new HashSet<>())
                .add(request.voterId());

        election.getVotedUserIds().add(request.voterId());
        electionRepository.save(election);

        return VoteResponse.builder()
                .electionId(electionId)
                .voteType(request.voteType())
                .voterId(request.voterId())
                .build();
    }
}

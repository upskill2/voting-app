package com.voting.app.integration.service;

import com.voting.app.integration.base.BaseIntegrationTest;
import com.voting.app.domain.Election;
import com.voting.app.domain.ElectionCandidate;
import com.voting.app.domain.ElectionStatus;
import com.voting.app.domain.VoteType;
import com.voting.app.domain.Voter;
import com.voting.app.exception.AlreadyVotedException;
import com.voting.app.exception.CandidateNotFoundException;
import com.voting.app.exception.ElectionNotOpenException;
import com.voting.app.exception.VoterBlockedException;
import com.voting.app.repository.ElectionRepository;
import com.voting.app.repository.VoterRepository;
import com.voting.app.service.VoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class VoteServiceTest extends BaseIntegrationTest {

    @Autowired VoteService voteService;
    @Autowired VoterRepository voterRepository;
    @Autowired ElectionRepository electionRepository;

    @BeforeEach
    void setUp() {
        voterRepository.deleteAll();
        electionRepository.deleteAll();
    }

    @Test
    void castVote_success_recordsVoteAndReturnsConfirmation() {
        var voter = voterRepository.save(Voter.builder().firstName("Alice").lastName("S").email("alice@test.com").build());
        var candidate = ElectionCandidate.builder().candidateId("cand-1").build();
        var election = electionRepository.save(Election.builder()
                .name("Test Election").status(ElectionStatus.OPEN)
                .candidates(new java.util.ArrayList<>(List.of(candidate)))
                .build());

        var response = voteService.castVote(election.getId(), voter.getId(), "cand-1", VoteType.PRO);

        assertThat(response.electionId()).isEqualTo(election.getId());
        assertThat(response.candidateId()).isEqualTo("cand-1");
        assertThat(response.voteType()).isEqualTo(VoteType.PRO);
        assertThat(response.voterId()).isEqualTo(voter.getId());

        var updated = electionRepository.findById(election.getId()).orElseThrow();
        assertThat(updated.hasVoted(voter.getId())).isTrue();
        assertThat(updated.getCandidates().get(0).getVotes().get(VoteType.PRO)).contains(voter.getId());
    }

    @Test
    void castVote_blockedVoter_throwsVoterBlockedException() {
        var voter = voterRepository.save(Voter.builder().firstName("Bob").lastName("J").email("bob@test.com").blocked(true).build());
        var candidate = ElectionCandidate.builder().candidateId("cand-1").build();
        var election = electionRepository.save(Election.builder()
                .name("E1").status(ElectionStatus.OPEN)
                .candidates(new java.util.ArrayList<>(List.of(candidate)))
                .build());

        assertThatThrownBy(() ->
                voteService.castVote(election.getId(), voter.getId(), "cand-1", VoteType.PRO)
        ).isInstanceOf(VoterBlockedException.class);
    }

    @Test
    void castVote_electionNotOpen_throwsElectionNotOpenException() {
        var voter = voterRepository.save(Voter.builder().firstName("Carol").lastName("W").email("carol@test.com").build());
        var candidate = ElectionCandidate.builder().candidateId("cand-1").build();
        var election = electionRepository.save(Election.builder()
                .name("E1").status(ElectionStatus.DRAFT)
                .candidates(new java.util.ArrayList<>(List.of(candidate)))
                .build());

        assertThatThrownBy(() ->
                voteService.castVote(election.getId(), voter.getId(), "cand-1", VoteType.PRO)
        ).isInstanceOf(ElectionNotOpenException.class);
    }

    @Test
    void castVote_candidateNotInElection_throwsCandidateNotFoundException() {
        var voter = voterRepository.save(Voter.builder().firstName("Eve").lastName("X").email("eve@test.com").build());
        var election = electionRepository.save(Election.builder().name("E1").status(ElectionStatus.OPEN).build());

        assertThatThrownBy(() ->
                voteService.castVote(election.getId(), voter.getId(), "non-existent-cand", VoteType.PRO)
        ).isInstanceOf(CandidateNotFoundException.class);
    }

    @Test
    void castVote_alreadyVoted_throwsAlreadyVotedException() {
        var voter = voterRepository.save(Voter.builder().firstName("Dave").lastName("L").email("dave@test.com").build());
        var candidate = ElectionCandidate.builder().candidateId("cand-1").build();
        var election = electionRepository.save(Election.builder()
                .name("E1").status(ElectionStatus.OPEN)
                .candidates(new java.util.ArrayList<>(List.of(candidate)))
                .build());

        voteService.castVote(election.getId(), voter.getId(), "cand-1", VoteType.PRO);

        assertThatThrownBy(() ->
                voteService.castVote(election.getId(), voter.getId(), "cand-1", VoteType.AGAINST)
        ).isInstanceOf(AlreadyVotedException.class);
    }
}


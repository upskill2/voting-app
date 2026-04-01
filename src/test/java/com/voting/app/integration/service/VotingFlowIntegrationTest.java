package com.voting.app.integration.service;

import com.voting.app.domain.Candidate;
import com.voting.app.domain.Election;
import com.voting.app.domain.ElectionCandidate;
import com.voting.app.domain.ElectionStatus;
import com.voting.app.domain.VoteType;
import com.voting.app.domain.Voter;
import com.voting.app.dto.response.CandidateResultResponse;
import com.voting.app.dto.response.ElectionResultsResponse;
import com.voting.app.dto.response.ElectionSummaryResponse;
import com.voting.app.integration.base.BaseIntegrationTest;
import com.voting.app.repository.CandidateRepository;
import com.voting.app.repository.ElectionRepository;
import com.voting.app.repository.VoterRepository;
import com.voting.app.service.ElectionService;
import com.voting.app.service.VoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full voting flow: multiple candidates per election, multiple voters, correct DTO counts.
 */
@SpringBootTest
class VotingFlowIntegrationTest extends BaseIntegrationTest {

    @Autowired VoteService voteService;
    @Autowired ElectionService electionService;
    @Autowired VoterRepository voterRepository;
    @Autowired ElectionRepository electionRepository;
    @Autowired CandidateRepository candidateRepository;

    private Voter alice, bob, carol, dave;
    private Candidate candidateA, candidateB, candidateC;
    private Election election;

    @BeforeEach
    void setUp() {
        voterRepository.deleteAll();
        electionRepository.deleteAll();
        candidateRepository.deleteAll();

        alice = voterRepository.save(Voter.builder().firstName("Alice").lastName("A").email("alice@test.com").build());
        bob   = voterRepository.save(Voter.builder().firstName("Bob").lastName("B").email("bob@test.com").build());
        carol = voterRepository.save(Voter.builder().firstName("Carol").lastName("C").email("carol@test.com").build());
        dave  = voterRepository.save(Voter.builder().firstName("Dave").lastName("D").email("dave@test.com").build());

        candidateA = candidateRepository.save(Candidate.builder().name("Candidate A").description("Party A").build());
        candidateB = candidateRepository.save(Candidate.builder().name("Candidate B").description("Party B").build());
        candidateC = candidateRepository.save(Candidate.builder().name("Candidate C").description("Party C").build());

        election = electionRepository.save(Election.builder()
                .name("Mayor Election 2025")
                .status(ElectionStatus.OPEN)
                .candidates(new ArrayList<>(List.of(
                        ElectionCandidate.builder().candidateId(candidateA.getId()).build(),
                        ElectionCandidate.builder().candidateId(candidateB.getId()).build(),
                        ElectionCandidate.builder().candidateId(candidateC.getId()).build()
                )))
                .build());
    }

    // ─── cast vote correctness ────────────────────────────────────────────────

    @Test
    void castVote_multipleVoters_eachVoteRecordedOnCorrectCandidate() {
        voteService.castVote(election.getId(), alice.getId(), candidateA.getId(), VoteType.PRO);
        voteService.castVote(election.getId(), bob.getId(),   candidateA.getId(), VoteType.AGAINST);
        voteService.castVote(election.getId(), carol.getId(), candidateB.getId(), VoteType.PRO);
        voteService.castVote(election.getId(), dave.getId(),  candidateC.getId(), VoteType.ABSTAIN);

        Election saved = electionRepository.findById(election.getId()).orElseThrow();

        ElectionCandidate ecA = candidateSlot(saved, candidateA.getId());
        assertThat(ecA.getVotes().get(VoteType.PRO)).containsExactly(alice.getId());
        assertThat(ecA.getVotes().get(VoteType.AGAINST)).containsExactly(bob.getId());
        assertThat(ecA.getVotes().getOrDefault(VoteType.ABSTAIN, java.util.Set.of())).isEmpty();

        ElectionCandidate ecB = candidateSlot(saved, candidateB.getId());
        assertThat(ecB.getVotes().get(VoteType.PRO)).containsExactly(carol.getId());

        ElectionCandidate ecC = candidateSlot(saved, candidateC.getId());
        assertThat(ecC.getVotes().get(VoteType.ABSTAIN)).containsExactly(dave.getId());

        assertThat(saved.getTotalVoteCount()).isEqualTo(4);
    }

    // ─── results DTO ─────────────────────────────────────────────────────────

    @Test
    void getResults_afterMultipleVotes_returnsCorrectPerCandidateCounts() {
        voteService.castVote(election.getId(), alice.getId(), candidateA.getId(), VoteType.PRO);
        voteService.castVote(election.getId(), bob.getId(),   candidateA.getId(), VoteType.PRO);
        voteService.castVote(election.getId(), carol.getId(), candidateB.getId(), VoteType.AGAINST);
        voteService.castVote(election.getId(), dave.getId(),  candidateC.getId(), VoteType.ABSTAIN);

        ElectionResultsResponse results = electionService.getResults(election.getId());

        assertThat(results.electionId()).isEqualTo(election.getId());
        assertThat(results.electionName()).isEqualTo("Mayor Election 2025");
        assertThat(results.totalVotes()).isEqualTo(4);
        assertThat(results.candidateResults()).hasSize(3);

        CandidateResultResponse resA = resultFor(results, candidateA.getId());
        assertThat(resA.votes().get(VoteType.PRO)).isEqualTo(2);
        assertThat(resA.votes().get(VoteType.AGAINST)).isEqualTo(0);
        assertThat(resA.votes().get(VoteType.ABSTAIN)).isEqualTo(0);
        assertThat(resA.totalVotes()).isEqualTo(2);

        CandidateResultResponse resB = resultFor(results, candidateB.getId());
        assertThat(resB.votes().get(VoteType.AGAINST)).isEqualTo(1);
        assertThat(resB.totalVotes()).isEqualTo(1);

        CandidateResultResponse resC = resultFor(results, candidateC.getId());
        assertThat(resC.votes().get(VoteType.ABSTAIN)).isEqualTo(1);
        assertThat(resC.totalVotes()).isEqualTo(1);
    }

    @Test
    void getResults_noVotesCast_returnsZeroCountsForAllCandidates() {
        ElectionResultsResponse results = electionService.getResults(election.getId());

        assertThat(results.totalVotes()).isZero();
        assertThat(results.candidateResults()).hasSize(3);
        results.candidateResults().forEach(r -> {
            assertThat(r.totalVotes()).isZero();
            assertThat(r.votes().get(VoteType.PRO)).isZero();
            assertThat(r.votes().get(VoteType.AGAINST)).isZero();
            assertThat(r.votes().get(VoteType.ABSTAIN)).isZero();
        });
    }

    // ─── hasVoted flag ────────────────────────────────────────────────────────

    @Test
    void getElectionsForVoter_hasVotedFlagCorrectForMultipleVoters() {
        voteService.castVote(election.getId(), alice.getId(), candidateA.getId(), VoteType.PRO);

        Page<ElectionSummaryResponse> alicePage =
                electionService.getElectionsForVoter(alice.getId(), PageRequest.of(0, 10));
        Page<ElectionSummaryResponse> bobPage =
                electionService.getElectionsForVoter(bob.getId(), PageRequest.of(0, 10));

        assertThat(alicePage.getContent().get(0).hasVoted()).isTrue();
        assertThat(bobPage.getContent().get(0).hasVoted()).isFalse();
    }

    @Test
    void getElectionsForVoter_multipleElections_hasVotedFlagPerElection() {
        Election otherElection = electionRepository.save(Election.builder()
                .name("Council Election 2025")
                .status(ElectionStatus.OPEN)
                .candidates(new ArrayList<>(List.of(
                        ElectionCandidate.builder().candidateId(candidateA.getId()).build()
                )))
                .build());

        voteService.castVote(election.getId(), alice.getId(), candidateA.getId(), VoteType.PRO);

        Page<ElectionSummaryResponse> page =
                electionService.getElectionsForVoter(alice.getId(), PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);

        ElectionSummaryResponse mayorSummary = page.getContent().stream()
                .filter(e -> e.id().equals(election.getId())).findFirst().orElseThrow();
        ElectionSummaryResponse councilSummary = page.getContent().stream()
                .filter(e -> e.id().equals(otherElection.getId())).findFirst().orElseThrow();

        assertThat(mayorSummary.hasVoted()).isTrue();
        assertThat(councilSummary.hasVoted()).isFalse();
    }

    // ─── election candidateIds in response ───────────────────────────────────

    @Test
    void electionResponse_containsAllCandidateIds() {
        var response = electionService.getResults(election.getId());

        List<String> idsFromResults = response.candidateResults().stream()
                .map(CandidateResultResponse::candidateId)
                .toList();

        assertThat(idsFromResults).containsExactlyInAnyOrder(
                candidateA.getId(), candidateB.getId(), candidateC.getId());
    }

    // ─── helpers ─────────────────────────────────────────────────────────────

    private ElectionCandidate candidateSlot(Election e, String candidateId) {
        return e.getCandidates().stream()
                .filter(c -> c.getCandidateId().equals(candidateId))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Candidate not found: " + candidateId));
    }

    private CandidateResultResponse resultFor(ElectionResultsResponse results, String candidateId) {
        return results.candidateResults().stream()
                .filter(r -> r.candidateId().equals(candidateId))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Result not found for candidate: " + candidateId));
    }
}


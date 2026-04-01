package com.voting.app.integration.service;

import com.voting.app.domain.Candidate;
import com.voting.app.domain.Election;
import com.voting.app.domain.ElectionCandidate;
import com.voting.app.domain.ElectionStatus;
import com.voting.app.domain.Voter;
import com.voting.app.domain.VoteType;
import com.voting.app.dto.request.CreateElectionRequest;
import com.voting.app.dto.request.UpdateElectionRequest;
import com.voting.app.dto.response.ElectionResponse;
import com.voting.app.exception.CandidateNotFoundException;
import com.voting.app.exception.ElectionNotFoundException;
import com.voting.app.exception.VoterNotFoundException;
import com.voting.app.integration.base.BaseIntegrationTest;
import com.voting.app.repository.CandidateRepository;
import com.voting.app.repository.ElectionRepository;
import com.voting.app.repository.VoterRepository;
import com.voting.app.service.ElectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class ElectionServiceTest extends BaseIntegrationTest {

    @Autowired ElectionService electionService;
    @Autowired ElectionRepository electionRepository;
    @Autowired VoterRepository voterRepository;
    @Autowired CandidateRepository candidateRepository;

    @BeforeEach
    void setUp() {
        electionRepository.deleteAll();
        voterRepository.deleteAll();
        candidateRepository.deleteAll();
    }

    @Test
    void createElection_success_persistsElection() {
        var response = electionService.createElection(new CreateElectionRequest("Test Election"));

        assertThat(response.id()).isNotNull();
        assertThat(response.name()).isEqualTo("Test Election");
        assertThat(response.status()).isEqualTo(ElectionStatus.DRAFT);
        assertThat(electionRepository.count()).isEqualTo(1);
    }

    @Test
    void updateElection_success_updatesNameAndStatus() {
        var election = electionRepository.save(Election.builder().name("Old Name").build());

        var response = electionService.updateElection(
                election.getId(), new UpdateElectionRequest("New Name", ElectionStatus.OPEN, null));

        assertThat(response.name()).isEqualTo("New Name");
        assertThat(response.status()).isEqualTo(ElectionStatus.OPEN);
    }

    @Test
    void updateElection_notFound_throwsException() {
        assertThatThrownBy(() ->
                electionService.updateElection("nonexistent", new UpdateElectionRequest("X", ElectionStatus.OPEN, null))
        ).isInstanceOf(ElectionNotFoundException.class);
    }

    @Test
    void updateElection_withCandidateIds_addsCandidatesToElection() {
        var election = electionRepository.save(Election.builder().name("E1").status(ElectionStatus.DRAFT).build());
        var candA = candidateRepository.save(Candidate.builder().name("Alice").build());
        var candB = candidateRepository.save(Candidate.builder().name("Bob").build());

        ElectionResponse response = electionService.updateElection(election.getId(),
                new UpdateElectionRequest("E1", ElectionStatus.OPEN, List.of(candA.getId(), candB.getId())));

        assertThat(response.candidateIds()).containsExactlyInAnyOrder(candA.getId(), candB.getId());
        assertThat(electionRepository.findById(election.getId()).orElseThrow().getCandidates()).hasSize(2);
    }

    @Test
    void updateElection_withCandidateIds_removesUnlistedCandidates() {
        var candA = candidateRepository.save(Candidate.builder().name("Alice").build());
        var candB = candidateRepository.save(Candidate.builder().name("Bob").build());
        var election = electionRepository.save(Election.builder()
                .name("E1").status(ElectionStatus.DRAFT)
                .candidates(new ArrayList<>(List.of(
                        ElectionCandidate.builder().candidateId(candA.getId()).build(),
                        ElectionCandidate.builder().candidateId(candB.getId()).build()
                ))).build());

        // remove candB by omitting it from the list
        ElectionResponse response = electionService.updateElection(election.getId(),
                new UpdateElectionRequest("E1", ElectionStatus.OPEN, List.of(candA.getId())));

        assertThat(response.candidateIds()).containsExactly(candA.getId());
    }

    @Test
    void updateElection_withCandidateIds_preservesVotesForRetainedCandidates() {
        var candA = candidateRepository.save(Candidate.builder().name("Alice").build());
        var candB = candidateRepository.save(Candidate.builder().name("Bob").build());
        var voter = voterRepository.save(Voter.builder().firstName("V").lastName("V").email("v@test.com").build());

        var votesMap = new EnumMap<VoteType, Set<String>>(VoteType.class);
        votesMap.put(VoteType.PRO, new HashSet<>(Set.of(voter.getId())));
        var election = electionRepository.save(Election.builder()
                .name("E1").status(ElectionStatus.OPEN)
                .candidates(new ArrayList<>(List.of(
                        ElectionCandidate.builder().candidateId(candA.getId()).votes(votesMap).build(),
                        ElectionCandidate.builder().candidateId(candB.getId()).build()
                ))).build());

        // keep candA (has votes), remove candB
        electionService.updateElection(election.getId(),
                new UpdateElectionRequest("E1", ElectionStatus.OPEN, List.of(candA.getId())));

        var updated = electionRepository.findById(election.getId()).orElseThrow();
        var retainedCandA = updated.getCandidates().stream()
                .filter(c -> c.getCandidateId().equals(candA.getId())).findFirst().orElseThrow();
        assertThat(retainedCandA.getVotes().get(VoteType.PRO)).contains(voter.getId());
    }

    @Test
    void updateElection_withInvalidCandidateId_throwsCandidateNotFoundException() {
        var election = electionRepository.save(Election.builder().name("E1").build());

        assertThatThrownBy(() -> electionService.updateElection(election.getId(),
                new UpdateElectionRequest("E1", ElectionStatus.OPEN, List.of("non-existent-id")))
        ).isInstanceOf(CandidateNotFoundException.class);
    }

    @Test
    void getElectionsForVoter_success_returnsPageWithHasVotedFlag() {
        var voter = voterRepository.save(Voter.builder().firstName("A").lastName("B").email("a@b.com").build());

        var votesMap = new EnumMap<VoteType, Set<String>>(VoteType.class);
        votesMap.put(VoteType.PRO, new HashSet<>(Set.of(voter.getId())));
        var electionCandidate = ElectionCandidate.builder().candidateId("cand-1").votes(votesMap).build();
        electionRepository.save(Election.builder()
                .name("E1")
                .candidates(new ArrayList<>(List.of(electionCandidate)))
                .build());

        var page = electionService.getElectionsForVoter(voter.getId(), PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).hasVoted()).isTrue();
    }

    @Test
    void getResults_success_returnsVoteBreakdown() {
        var election = electionRepository.save(Election.builder().name("E1").build());

        var response = electionService.getResults(election.getId());

        assertThat(response.electionId()).isEqualTo(election.getId());
        assertThat(response.totalVotes()).isZero();
        assertThat(response.candidateResults()).isNotNull();
    }

    @Test
    void deleteElection_success_removesFromDatabase() {
        var election = electionRepository.save(Election.builder().name("ToDelete").build());

        electionService.deleteElection(election.getId());

        assertThat(electionRepository.findById(election.getId())).isEmpty();
    }

    // ── searchElections ───────────────────────────────────────────────────────

    @Test
    void searchElections_partialName_returnsMatchingElections() {
        electionRepository.save(Election.builder().name("Mayor Election 2025").build());
        electionRepository.save(Election.builder().name("Council Election 2025").build());
        electionRepository.save(Election.builder().name("School Board Vote").build());

        var page = electionService.searchElections("election", null, PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting("name")
                .containsExactlyInAnyOrder("Mayor Election 2025", "Council Election 2025");
    }

    @Test
    void searchElections_caseInsensitive_returnsMatch() {
        electionRepository.save(Election.builder().name("Mayor Election 2025").build());

        var page = electionService.searchElections("MAYOR", null, PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).name()).isEqualTo("Mayor Election 2025");
    }

    @Test
    void searchElections_noMatch_returnsEmptyPage() {
        electionRepository.save(Election.builder().name("Mayor Election 2025").build());

        var page = electionService.searchElections("xyz-no-match", null, PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isZero();
        assertThat(page.getContent()).isEmpty();
    }

    @Test
    void searchElections_withoutVoterId_hasVotedAlwaysFalse() {
        var voter = voterRepository.save(Voter.builder().firstName("A").lastName("B").email("a@b.com").build());
        var votesMap = new EnumMap<VoteType, Set<String>>(VoteType.class);
        votesMap.put(VoteType.PRO, new HashSet<>(Set.of(voter.getId())));
        electionRepository.save(Election.builder()
                .name("Mayor Election 2025")
                .candidates(new ArrayList<>(List.of(
                        ElectionCandidate.builder().candidateId("cand-1").votes(votesMap).build()
                ))).build());

        var page = electionService.searchElections("Mayor", null, PageRequest.of(0, 10));

        assertThat(page.getContent().get(0).hasVoted()).isFalse();
    }

    @Test
    void searchElections_withVoterId_hasVotedReflectsActualVote() {
        var voter = voterRepository.save(Voter.builder().firstName("A").lastName("B").email("a@b.com").build());
        var votesMap = new EnumMap<VoteType, Set<String>>(VoteType.class);
        votesMap.put(VoteType.PRO, new HashSet<>(Set.of(voter.getId())));
        electionRepository.save(Election.builder()
                .name("Mayor Election 2025")
                .candidates(new ArrayList<>(List.of(
                        ElectionCandidate.builder().candidateId("cand-1").votes(votesMap).build()
                ))).build());
        electionRepository.save(Election.builder().name("Council Election 2025").build());

        var page = electionService.searchElections("election", voter.getId(), PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
        var mayor   = page.getContent().stream().filter(e -> e.name().contains("Mayor")).findFirst().orElseThrow();
        var council = page.getContent().stream().filter(e -> e.name().contains("Council")).findFirst().orElseThrow();
        assertThat(mayor.hasVoted()).isTrue();
        assertThat(council.hasVoted()).isFalse();
    }

    @Test
    void searchElections_invalidVoterId_throwsVoterNotFoundException() {
        electionRepository.save(Election.builder().name("Mayor Election 2025").build());

        assertThatThrownBy(() ->
                electionService.searchElections("Mayor", "non-existent-voter-id", PageRequest.of(0, 10))
        ).isInstanceOf(VoterNotFoundException.class);
    }

    @Test
    void searchElections_pagination_returnsCorrectSlice() {
        for (int i = 1; i <= 5; i++) {
            electionRepository.save(Election.builder().name("Election " + i).build());
        }

        var page = electionService.searchElections("election", null, PageRequest.of(0, 3));

        assertThat(page.getTotalElements()).isEqualTo(5);
        assertThat(page.getContent()).hasSize(3);
        assertThat(page.getTotalPages()).isEqualTo(2);
    }
}


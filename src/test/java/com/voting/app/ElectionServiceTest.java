package com.voting.app;

import com.voting.app.domain.Election;
import com.voting.app.domain.ElectionStatus;
import com.voting.app.domain.Voter;
import com.voting.app.dto.request.CreateElectionRequest;
import com.voting.app.dto.request.UpdateElectionRequest;
import com.voting.app.exception.ElectionNotFoundException;
import com.voting.app.repository.ElectionRepository;
import com.voting.app.repository.VoterRepository;
import com.voting.app.service.ElectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class ElectionServiceTest extends AbstractIntegrationTest {

    @Autowired ElectionService electionService;
    @Autowired ElectionRepository electionRepository;
    @Autowired VoterRepository voterRepository;

    @BeforeEach
    void setUp() {
        electionRepository.deleteAll();
        voterRepository.deleteAll();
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
                election.getId(),
                new UpdateElectionRequest("New Name", ElectionStatus.OPEN)
        );

        assertThat(response.name()).isEqualTo("New Name");
        assertThat(response.status()).isEqualTo(ElectionStatus.OPEN);
    }

    @Test
    void updateElection_notFound_throwsException() {
        assertThatThrownBy(() ->
                electionService.updateElection("nonexistent", new UpdateElectionRequest("X", ElectionStatus.OPEN))
        ).isInstanceOf(ElectionNotFoundException.class);
    }

    @Test
    void getElectionsForVoter_success_returnsPageWithHasVotedFlag() {
        var voter = voterRepository.save(Voter.builder().firstName("A").lastName("B").email("a@b.com").build());
        var election = electionRepository.save(Election.builder().name("E1").build());
        election.getVotedUserIds().add(voter.getId());
        electionRepository.save(election);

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
        assertThat(response.results()).isNotNull();
    }

    @Test
    void deleteElection_success_removesFromDatabase() {
        var election = electionRepository.save(Election.builder().name("ToDelete").build());

        electionService.deleteElection(election.getId());

        assertThat(electionRepository.findById(election.getId())).isEmpty();
    }
}


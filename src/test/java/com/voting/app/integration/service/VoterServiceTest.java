package com.voting.app.integration.service;

import com.voting.app.integration.base.BaseIntegrationTest;
import com.voting.app.domain.Voter;
import com.voting.app.dto.request.CreateVoterRequest;
import com.voting.app.exception.VoterNotFoundException;
import com.voting.app.repository.VoterRepository;
import com.voting.app.service.VoterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class VoterServiceTest extends BaseIntegrationTest {

    @Autowired
    VoterService voterService;
    @Autowired VoterRepository voterRepository;

    @BeforeEach
    void setUp() { voterRepository.deleteAll(); }

    @Test
    void createVoter_success_returnsPersistedVoter() {
        var r = voterService.createVoter(new CreateVoterRequest("Alice", "Smith", "alice@test.com"));
        assertThat(r.id()).isNotNull();
        assertThat(r.email()).isEqualTo("alice@test.com");
        assertThat(r.blocked()).isFalse();
        assertThat(voterRepository.count()).isEqualTo(1);
    }

    @Test
    void getVoters_success_returnsPaginatedList() {
        voterRepository.save(Voter.builder().firstName("A").lastName("A").email("a@test.com").build());
        voterRepository.save(Voter.builder().firstName("B").lastName("B").email("b@test.com").build());
        assertThat(voterService.getVoters(PageRequest.of(0, 10)).getTotalElements()).isEqualTo(2);
    }

    @Test
    void blockVoter_success_setsBlockedTrue() {
        var v = voterRepository.save(Voter.builder().firstName("Bob").lastName("J").email("bob@test.com").build());
        assertThat(voterService.blockVoter(v.getId()).blocked()).isTrue();
        assertThat(voterRepository.findById(v.getId()).orElseThrow().isBlocked()).isTrue();
    }

    @Test
    void unblockVoter_success_setsBlockedFalse() {
        var v = voterRepository.save(Voter.builder().firstName("C").lastName("W").email("c@test.com").blocked(true).build());
        assertThat(voterService.unblockVoter(v.getId()).blocked()).isFalse();
    }

    @Test
    void blockVoter_unknownId_throwsVoterNotFoundException() {
        assertThatThrownBy(() -> voterService.blockVoter("no-such-id"))
                .isInstanceOf(VoterNotFoundException.class)
                .hasMessageContaining("no-such-id");
    }

    @Test
    void unblockVoter_unknownId_throwsVoterNotFoundException() {
        assertThatThrownBy(() -> voterService.unblockVoter("no-such-id"))
                .isInstanceOf(VoterNotFoundException.class);
    }
}


package com.voting.app.integration;

import com.voting.app.dto.request.CreateVoterRequest;
import com.voting.app.dto.response.VoterResponse;
import com.voting.app.integration.base.BaseIntegrationTest;
import com.voting.app.repository.VoterRepository;
import com.voting.app.service.VoterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class DuplicateEmailTest extends BaseIntegrationTest {

    @Autowired
    private VoterService voterService;

    @Autowired
    private VoterRepository voterRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void setUp() {
        // Clean up the voters collection before each test
        voterRepository.deleteAll();
    }

    @Test
    void shouldThrow409_whenCreatingVoterWithDuplicateEmail() {
        // Given: Check indexes exist
        var indexes = mongoTemplate.indexOps("voters").getIndexInfo();
        System.out.println("📋 Indexes on voters collection: " + indexes);

        // Given: First voter is created successfully
        String email = "duplicate@test.com";
        CreateVoterRequest firstRequest = new CreateVoterRequest("John", "Doe", email);
        VoterResponse firstVoter = voterService.createVoter(firstRequest);
        System.out.println("✅ First voter created: " + firstVoter);

        // Verify first voter exists
        long count = voterRepository.count();
        assertThat(count).isEqualTo(1);

        // When & Then: Second voter with same email should throw DuplicateKeyException
        CreateVoterRequest secondRequest = new CreateVoterRequest("Jane", "Smith", email);
        assertThatThrownBy(() -> voterService.createVoter(secondRequest))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessageContaining("duplicate key");

        // Verify only one voter exists
        count = voterRepository.count();
        assertThat(count).isEqualTo(1);

        System.out.println("✅ Duplicate email correctly throws DuplicateKeyException (409)");
    }
}


package com.voting.app;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MongoDatabaseNameTest {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Test
    void shouldUseCorrectDatabaseName() {
        String databaseName = mongoTemplate.getDb().getName();
        assertThat(databaseName).isEqualTo("elections_app");
        System.out.println("✅ Using correct database: " + databaseName);
    }
}


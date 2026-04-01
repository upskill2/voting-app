package com.voting.app.integration.base;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Shared base for all integration tests.
 * Starts a single MongoDB container that is reused across ALL test classes.
 * The static block ensures the container starts only once.
 */
public abstract class BaseIntegrationTest {

    static final MongoDBContainer MONGO;

    static {
        MONGO = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));
        MONGO.start();
    }

    @DynamicPropertySource
    static void mongoProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri",
                () -> MONGO.getReplicaSetUrl("elections_app-test"));
    }
}


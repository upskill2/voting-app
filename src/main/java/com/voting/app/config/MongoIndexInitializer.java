package com.voting.app.config;

import com.voting.app.domain.Election;
import com.voting.app.domain.Voter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.data.mongodb.core.index.IndexResolver;
import org.springframework.data.mongodb.core.index.MongoPersistentEntityIndexResolver;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.stereotype.Component;

/**
 * Ensures MongoDB indexes are created on application startup.
 * This is necessary because auto-index-creation might not work with custom MongoConfig.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MongoIndexInitializer {

    private final MongoTemplate mongoTemplate;
    private final MongoMappingContext mongoMappingContext;

    @EventListener(ApplicationReadyEvent.class)
    public void initializeIndexes() {
        log.info("Initializing MongoDB indexes...");

        // Create indexes for Voter entity
        createIndexesFor(Voter.class);

        // Create indexes for Election entity
        createIndexesFor(Election.class);

        log.info("MongoDB indexes initialized successfully");
    }

    private void createIndexesFor(Class<?> entityClass) {
        IndexOperations indexOps = mongoTemplate.indexOps(entityClass);
        IndexResolver resolver = new MongoPersistentEntityIndexResolver(mongoMappingContext);

        resolver.resolveIndexFor(entityClass).forEach(indexOps::ensureIndex);

        log.info("Created indexes for {}: {}", entityClass.getSimpleName(),
                indexOps.getIndexInfo().stream()
                        .map(idx -> idx.getName())
                        .toList());
    }
}


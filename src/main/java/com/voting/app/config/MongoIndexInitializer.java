package com.voting.app.config;

import com.voting.app.domain.Candidate;
import com.voting.app.domain.Election;
import com.voting.app.domain.Voter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.data.mongodb.core.index.IndexResolver;
import org.springframework.data.mongodb.core.index.MongoPersistentEntityIndexResolver;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MongoIndexInitializer {

    private final MongoTemplate mongoTemplate;
    private final MongoMappingContext mongoMappingContext;

    @EventListener(ApplicationReadyEvent.class)
    public void initializeIndexes() {
        log.info("Initializing MongoDB indexes...");
        createIndexesFor(Voter.class);
        createIndexesFor(Election.class);
        createIndexesFor(Candidate.class);
        log.info("MongoDB indexes initialized successfully");
    }

    private void createIndexesFor(Class<?> entityClass) {
        IndexOperations indexOps = mongoTemplate.indexOps(entityClass);
        IndexResolver resolver = new MongoPersistentEntityIndexResolver(mongoMappingContext);
        resolver.resolveIndexFor(entityClass).forEach(indexOps::createIndex);
        log.info("Created indexes for {}: {}", entityClass.getSimpleName(),
                indexOps.getIndexInfo().stream().map(IndexInfo::getName).toList());
    }
}


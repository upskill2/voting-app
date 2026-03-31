package com.voting.app.repository;

import com.voting.app.domain.Voter;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface VoterRepository extends MongoRepository<Voter, String> {
}


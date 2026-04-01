package com.voting.app.repository;

import com.voting.app.domain.Election;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ElectionRepository extends MongoRepository<Election, String> {

    Page<Election> findByNameContainingIgnoreCase(String name, Pageable pageable);
}


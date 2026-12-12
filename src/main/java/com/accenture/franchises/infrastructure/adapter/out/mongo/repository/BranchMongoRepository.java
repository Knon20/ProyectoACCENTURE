package com.accenture.franchises.infrastructure.adapter.out.mongo.repository;

import com.accenture.franchises.infrastructure.adapter.out.mongo.document.BranchDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface BranchMongoRepository extends ReactiveMongoRepository<BranchDocument, String> {
    Flux<BranchDocument> findByFranchiseId(String franchiseId);
}
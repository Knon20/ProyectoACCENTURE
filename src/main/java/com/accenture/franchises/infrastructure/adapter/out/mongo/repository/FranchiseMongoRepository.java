package com.accenture.franchises.infrastructure.adapter.out.mongo.repository;

import com.accenture.franchises.infrastructure.adapter.out.mongo.document.FranchiseDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface FranchiseMongoRepository extends ReactiveMongoRepository<FranchiseDocument, String> {}


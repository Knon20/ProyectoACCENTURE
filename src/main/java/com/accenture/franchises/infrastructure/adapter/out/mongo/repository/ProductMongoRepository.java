package com.accenture.franchises.infrastructure.adapter.out.mongo.repository;

import com.accenture.franchises.infrastructure.adapter.out.mongo.document.ProductDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface ProductMongoRepository extends ReactiveMongoRepository<ProductDocument, String> {
    Mono<ProductDocument> findByIdAndBranchId(String id, String branchId);
    Mono<ProductDocument> findFirstByBranchIdOrderByStockDesc(String branchId);
}

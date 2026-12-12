package com.accenture.franchises.domain.port.out;

import com.accenture.franchises.domain.model.Franchise;
import reactor.core.publisher.Mono;

public interface FranchiseRepositoryPort {
    Mono<Franchise> save(Franchise franchise);
    Mono<Franchise> findById(String id);
    Mono<Boolean> existsById(String id);
}
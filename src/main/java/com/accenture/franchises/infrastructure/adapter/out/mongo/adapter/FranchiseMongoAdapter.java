package com.accenture.franchises.infrastructure.adapter.out.mongo.adapter;

import com.accenture.franchises.domain.model.Franchise;
import com.accenture.franchises.domain.port.out.FranchiseRepositoryPort;
import com.accenture.franchises.infrastructure.adapter.out.mongo.mapper.MongoDocumentMapper;
import com.accenture.franchises.infrastructure.adapter.out.mongo.repository.FranchiseMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class FranchiseMongoAdapter implements FranchiseRepositoryPort {

    private final FranchiseMongoRepository repository;

    public FranchiseMongoAdapter(FranchiseMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        return repository.save(MongoDocumentMapper.toDocument(franchise))
                .map(MongoDocumentMapper::toDomain);
    }

    @Override
    public Mono<Franchise> findById(String id) {
        return repository.findById(id)
                .map(MongoDocumentMapper::toDomain);
    }

    @Override
    public Mono<Boolean> existsById(String id) {
        return repository.existsById(id);
    }
}
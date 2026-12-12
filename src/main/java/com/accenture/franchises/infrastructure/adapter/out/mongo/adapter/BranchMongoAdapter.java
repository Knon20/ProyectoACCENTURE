package com.accenture.franchises.infrastructure.adapter.out.mongo.adapter;

import com.accenture.franchises.domain.model.Branch;
import com.accenture.franchises.domain.port.out.BranchRepositoryPort;
import com.accenture.franchises.infrastructure.adapter.out.mongo.mapper.MongoDocumentMapper;
import com.accenture.franchises.infrastructure.adapter.out.mongo.repository.BranchMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class BranchMongoAdapter implements BranchRepositoryPort {

    private final BranchMongoRepository repository;

    public BranchMongoAdapter(BranchMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Branch> save(Branch branch) {
        return repository.save(MongoDocumentMapper.toDocument(branch))
                .map(MongoDocumentMapper::toDomain);
    }

    @Override
    public Mono<Branch> findById(String id) {
        return repository.findById(id)
                .map(MongoDocumentMapper::toDomain);

    }

    @Override
    public Mono<Boolean> existsById(String id) {
        return repository.existsById(id);
    }

    @Override
    public Flux<Branch> findByFranchiseId(String franchiseId) {
        return repository.findByFranchiseId(franchiseId)
                .map(MongoDocumentMapper::toDomain);
    }
}

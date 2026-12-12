package com.accenture.franchises.infrastructure.adapter.out.mongo.adapter;

import com.accenture.franchises.domain.model.Product;
import com.accenture.franchises.domain.port.out.ProductRepositoryPort;
import com.accenture.franchises.infrastructure.adapter.out.mongo.mapper.MongoDocumentMapper;
import com.accenture.franchises.infrastructure.adapter.out.mongo.repository.ProductMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class ProductMongoAdapter implements ProductRepositoryPort {

    private final ProductMongoRepository repository;

    public ProductMongoAdapter(ProductMongoRepository repository) {
        this.repository = repository;
    }


    @Override
    public Mono<Product> save(Product product) {
        return repository.save(MongoDocumentMapper.toDocument(product))
                .map(MongoDocumentMapper::toDomain);
    }

    @Override
    public Mono<Product> findById(String id) {
        return repository.findById(id)
                .map(MongoDocumentMapper::toDomain);
    }

    @Override
    public Mono<Product> findByIdAndBranchId(String id, String branchId) {
        return repository.findByIdAndBranchId(id, branchId)
                .map(MongoDocumentMapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        return repository.deleteById(id);
    }

    @Override
    public Mono<Product> findTopByBranchIdOrderByStockDesc(String branchId) {
        return repository.findFirstByBranchIdOrderByStockDesc(branchId)
                .map(MongoDocumentMapper::toDomain);
    }

}
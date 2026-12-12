package com.accenture.franchises.domain.port.out;

import com.accenture.franchises.domain.model.Product;
import reactor.core.publisher.Mono;

public interface ProductRepositoryPort {
    Mono<Product> save(Product product);
    Mono<Product> findById(String id);
    Mono<Product> findByIdAndBranchId(String id, String branchId);
    Mono<Void> deleteById(String id);
    Mono<Product> findTopByBranchIdOrderByStockDesc(String branchId);
}

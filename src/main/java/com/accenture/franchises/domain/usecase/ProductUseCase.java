package com.accenture.franchises.domain.usecase;

import com.accenture.franchises.domain.exception.DomainValidationException;
import com.accenture.franchises.domain.exception.ResourceNotFoundException;
import com.accenture.franchises.domain.model.Product;
import com.accenture.franchises.domain.port.out.BranchRepositoryPort;
import com.accenture.franchises.domain.port.out.ProductRepositoryPort;
import reactor.core.publisher.Mono;

public class ProductUseCase {

    private final ProductRepositoryPort productRepository;
    private final BranchRepositoryPort branchRepository;

    public ProductUseCase(ProductRepositoryPort productRepository,
                          BranchRepositoryPort branchRepository) {
        this.productRepository = productRepository;
        this.branchRepository = branchRepository;
    }

    public Mono<Product> addProductToBranch(String branchId, String name, Integer stock) {
        if (name == null || name.isBlank()) {
            return Mono.error(new DomainValidationException("Product name cannot be blank"));
        }
        if (stock == null || stock < 0) {
            return Mono.error(new DomainValidationException("Stock cannot be negative"));
        }

        return branchRepository.existsById(branchId)
                .filter(Boolean.TRUE::equals)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Branch not found: " + branchId)))
                .flatMap(exists -> productRepository.save(new Product(null, name.trim(), branchId, stock)));
    }
    
    public Mono<Void> deleteProductFromBranch(String branchId, String productId) {
        return productRepository.findByIdAndBranchId(productId, branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product not found in the specified branch: " + productId)))
                .flatMap(product -> productRepository.deleteById(product.id()));
    }

    public Mono<Product> updateProductStock(String productId, String branchId, Integer newStock) {
        if (newStock == null || newStock < 0) {
            return Mono.error(new DomainValidationException("Stock cannot be negative"));
        }

        return productRepository.findByIdAndBranchId(productId, branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product not found in the specified branch: " + productId)))
                .map(product -> product.withStock(newStock))
                .flatMap(productRepository::save);
    }

    public Mono<Product> updateProductName(String productId, String branchId, String newName) {
        if (newName == null || newName.isBlank()) {
            return Mono.error(new DomainValidationException("Product name cannot be blank"));
        }

        return productRepository.findByIdAndBranchId(productId, branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product not found in the specified branch: " + productId)))
                .map(product -> product.withName(newName.trim()))
                .flatMap(productRepository::save);
    }
}

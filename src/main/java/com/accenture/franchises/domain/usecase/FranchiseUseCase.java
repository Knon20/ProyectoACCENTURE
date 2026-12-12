package com.accenture.franchises.domain.usecase;

import com.accenture.franchises.domain.port.out.BranchRepositoryPort;
import com.accenture.franchises.domain.port.out.FranchiseRepositoryPort;
import com.accenture.franchises.domain.port.out.ProductRepositoryPort;
import com.accenture.franchises.domain.exception.DomainValidationException;
import com.accenture.franchises.domain.exception.ResourceNotFoundException;
import com.accenture.franchises.domain.model.Franchise;
import com.accenture.franchises.domain.model.BranchTopProduct;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

public class FranchiseUseCase {

    private final FranchiseRepositoryPort franchiseRepository;
    private final BranchRepositoryPort branchRepository;
    private final ProductRepositoryPort productRepository;
    
    public FranchiseUseCase(FranchiseRepositoryPort franchiseRepository, BranchRepositoryPort branchRepository, ProductRepositoryPort productRepository) {
        this.franchiseRepository = franchiseRepository;
        this.branchRepository = branchRepository;
        this.productRepository = productRepository;
    }

    public Mono<Franchise> createFranchise(String name) {
        if (name == null || name.isBlank()) {
            return Mono.error(new DomainValidationException("Franchise name cannot be blank"));
        }
        return franchiseRepository.save(new Franchise(null, name.trim()));
    }

    public Mono<Franchise> updateFranchiseName(String franchiseId, String newName) {
        if (newName == null || newName.isBlank()) {
            return Mono.error(new DomainValidationException("Franchise name cannot be blank"));
        }

        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Franchise not found: " + franchiseId)))
                .map(franchise -> franchise.withName(newName.trim()))
                .flatMap(franchiseRepository::save);
    }

    public Flux<BranchTopProduct> getTopProductsByBranch(String franchiseId) {
        if (franchiseId == null || franchiseId.isBlank()) {
            return Flux.error(new DomainValidationException("Franchise ID cannot be blank"));
        }
        return franchiseRepository.existsById(franchiseId)
                .filter(Boolean.TRUE::equals)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Franchise not found: " + franchiseId)))
                .flatMapMany(exists -> branchRepository.findByFranchiseId(franchiseId))
                .flatMap(branch -> productRepository.findTopByBranchIdOrderByStockDesc(branch.id())
                        .map(product -> new BranchTopProduct(branch.id(), branch.name(), product)));
    }

}

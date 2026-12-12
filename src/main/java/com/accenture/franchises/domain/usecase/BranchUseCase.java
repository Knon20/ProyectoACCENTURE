package com.accenture.franchises.domain.usecase;

import com.accenture.franchises.domain.exception.DomainValidationException;
import com.accenture.franchises.domain.exception.ResourceNotFoundException;
import com.accenture.franchises.domain.model.Branch;
import com.accenture.franchises.domain.port.out.BranchRepositoryPort;
import com.accenture.franchises.domain.port.out.FranchiseRepositoryPort;
import reactor.core.publisher.Mono;

public class BranchUseCase {

    private final BranchRepositoryPort branchRepository;
    private final FranchiseRepositoryPort franchiseRepository;

    public BranchUseCase(BranchRepositoryPort branchRepository,
                         FranchiseRepositoryPort franchiseRepository) {
        this.branchRepository = branchRepository;
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<Branch> addBranchToFranchise(String franchiseId, String branchName) {
        if (branchName == null || branchName.isBlank()) {
            return Mono.error(new DomainValidationException("Branch name cannot be blank"));
        }

        return franchiseRepository.existsById(franchiseId)
                .filter(Boolean.TRUE::equals)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Franchise not found: " + franchiseId)))
                .flatMap(exists -> branchRepository.save(new Branch(null, branchName.trim(), franchiseId)));
    }

    public Mono<Branch> updateBranchName(String branchId, String newName) {
        if (newName == null || newName.isBlank()) {
            return Mono.error(new DomainValidationException("Branch name cannot be blank"));
        }

        return branchRepository.findById(branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Branch not found: " + branchId)))
                .map(branch -> branch.withName(newName.trim()))
                .flatMap(branchRepository::save);
    }
}
package com.accenture.franchises.domain.usecase;

import com.accenture.franchises.domain.exception.DomainValidationException;
import com.accenture.franchises.domain.exception.ResourceNotFoundException;
import com.accenture.franchises.domain.model.Branch;
import com.accenture.franchises.domain.port.out.BranchRepositoryPort;
import com.accenture.franchises.domain.port.out.FranchiseRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BranchUseCaseTest {

    @Mock
    private BranchRepositoryPort branchRepository;

    @Mock
    private FranchiseRepositoryPort franchiseRepository;

    @InjectMocks
    private BranchUseCase branchUseCase;

    @Test
    void addBranchToFranchise_shouldSaveBranch_whenFranchiseExists() {
        Branch saved = new Branch("b1", "Sucursal Norte", "f1");
        when(franchiseRepository.existsById("f1")).thenReturn(Mono.just(true));
        when(branchRepository.save(any(Branch.class))).thenReturn(Mono.just(saved));

        StepVerifier.create(branchUseCase.addBranchToFranchise("f1", "  Sucursal Norte  "))
                .expectNext(saved)
                .verifyComplete();

        verify(branchRepository).save(new Branch(null, "Sucursal Norte", "f1"));
    }

    @Test
    void addBranchToFranchise_shouldFailWithNotFound_whenFranchiseDoesNotExist() {
        when(franchiseRepository.existsById("f99")).thenReturn(Mono.just(false));

        StepVerifier.create(branchUseCase.addBranchToFranchise("f99", "Sucursal Sur"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(branchRepository, never()).save(any());
    }

    @Test
    void addBranchToFranchise_shouldFailWithValidation_whenNameIsBlank() {
        StepVerifier.create(branchUseCase.addBranchToFranchise("f1", "   "))
                .expectError(DomainValidationException.class)
                .verify();

        verify(franchiseRepository, never()).existsById(any());
    }

    @Test
    void updateBranchName_shouldUpdateName_whenBranchExists() {
        Branch existing = new Branch("b1", "Viejo Nombre", "f1");
        Branch updated = new Branch("b1", "Nuevo Nombre", "f1");
        when(branchRepository.findById("b1")).thenReturn(Mono.just(existing));
        when(branchRepository.save(updated)).thenReturn(Mono.just(updated));

        StepVerifier.create(branchUseCase.updateBranchName("b1", "Nuevo Nombre"))
                .expectNext(updated)
                .verifyComplete();
    }

    @Test
    void updateBranchName_shouldFailWithNotFound_whenBranchDoesNotExist() {
        when(branchRepository.findById("b99")).thenReturn(Mono.empty());

        StepVerifier.create(branchUseCase.updateBranchName("b99", "Nuevo Nombre"))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }
}
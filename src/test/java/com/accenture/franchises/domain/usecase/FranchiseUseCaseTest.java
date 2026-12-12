package com.accenture.franchises.domain.usecase;

import com.accenture.franchises.domain.exception.DomainValidationException;
import com.accenture.franchises.domain.exception.ResourceNotFoundException;
import com.accenture.franchises.domain.model.Branch;
import com.accenture.franchises.domain.model.BranchTopProduct;
import com.accenture.franchises.domain.model.Franchise;
import com.accenture.franchises.domain.model.Product;
import com.accenture.franchises.domain.port.out.BranchRepositoryPort;
import com.accenture.franchises.domain.port.out.FranchiseRepositoryPort;
import com.accenture.franchises.domain.port.out.ProductRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseUseCaseTest {

    @Mock
    private FranchiseRepositoryPort franchiseRepository;

    @Mock
    private BranchRepositoryPort branchRepository;

    @Mock
    private ProductRepositoryPort productRepository;

    @InjectMocks
    private FranchiseUseCase franchiseUseCase;

    @Test
    void createFranchise_shouldSaveFranchise_whenNameIsValid() {
        when(franchiseRepository.save(any())).thenReturn(Mono.just(new Franchise("f1", "Franchise A")));

        StepVerifier.create(franchiseUseCase.createFranchise("  Franchise A  "))
                .expectNextMatches(franchise -> franchise.id().equals("f1") && franchise.name().equals("Franchise A"))
                .verifyComplete();

        verify(franchiseRepository).save(new Franchise(null, "Franchise A"));
    }

    @Test
    void createFranchise_shouldFailWithValidation_whenNameIsBlank() {
        StepVerifier.create(franchiseUseCase.createFranchise("   "))
                .expectError(DomainValidationException.class)
                .verify();

        verify(franchiseRepository, never()).save(any());
    }

    @Test
    void updateFranchiseName_shouldUpdateName_whenFranchiseExists() {
        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(new Franchise("f1", "Old Name")));
        when(franchiseRepository.save(any())).thenReturn(Mono.just(new Franchise("f1", "New Name")));

        StepVerifier.create(franchiseUseCase.updateFranchiseName("f1", "  New Name  "))
                .expectNextMatches(franchise -> franchise.id().equals("f1") && franchise.name().equals("New Name"))
                .verifyComplete();

        verify(franchiseRepository).save(new Franchise("f1", "New Name"));
    }

    @Test
    void updateFranchiseName_shouldFailWithNotFound_whenFranchiseDoesNotExist() {
        when(franchiseRepository.findById("f99")).thenReturn(Mono.empty());

        StepVerifier.create(franchiseUseCase.updateFranchiseName("f99", "New Name"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(franchiseRepository, never()).save(any());
    }

    @Test
    void updateFranchiseName_shouldFailWithValidation_whenNameIsBlank() {
        StepVerifier.create(franchiseUseCase.updateFranchiseName("f1", "   "))
                .expectError(DomainValidationException.class)
                .verify();

        verify(franchiseRepository, never()).findById(any());
        verify(franchiseRepository, never()).save(any());
    }

    @Test
    void getTopProductsByBranch_shouldReturnTopProductForEachBranch() {
        // 1. ARRANGE: creamos datos de prueba
        Branch branch1 = new Branch("b1", "Sucursal Norte", "f1");
        Branch branch2 = new Branch("b2", "Sucursal Sur", "f1");
        Product prod1 = new Product("p1", "Laptop", "b1", 50);
        Product prod2 = new Product("p2", "Mouse", "b2", 120);

        BranchTopProduct expected1 = new BranchTopProduct("b1", "Sucursal Norte", prod1);
        BranchTopProduct expected2 = new BranchTopProduct("b2", "Sucursal Sur", prod2);

        // Le decimos a cada mock qué responder cuando el UseCase lo llame:
        when(franchiseRepository.existsById("f1")).thenReturn(Mono.just(true));
        when(branchRepository.findByFranchiseId("f1")).thenReturn(Flux.just(branch1, branch2));
        when(productRepository.findTopByBranchIdOrderByStockDesc("b1")).thenReturn(Mono.just(prod1));
        when(productRepository.findTopByBranchIdOrderByStockDesc("b2")).thenReturn(Mono.just(prod2));

        // 2. ACT + 3. ASSERT: StepVerifier se suscribe al Flux y verifica lo que sale
        StepVerifier.create(franchiseUseCase.getTopProductsByBranch("f1"))
                .expectNext(expected1, expected2)
                .verifyComplete();
    }

    @Test
    void getTopProductsByBranch_shouldFailWithNotFound_whenFranchiseDoesNotExist() {
        when(franchiseRepository.existsById("f99")).thenReturn(Mono.just(false));

        StepVerifier.create(franchiseUseCase.getTopProductsByBranch("f99"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(branchRepository, never()).findByFranchiseId(any());
        verify(productRepository, never()).findTopByBranchIdOrderByStockDesc(any());
    }

    @Test
    void getTopProductsByBranch_shouldFailWithValidation_whenFranchiseIdIsBlank() {
        StepVerifier.create(franchiseUseCase.getTopProductsByBranch("   "))
                .expectError(DomainValidationException.class)
                .verify();

        verify(franchiseRepository, never()).existsById(any());
        verify(branchRepository, never()).findByFranchiseId(any());
        verify(productRepository, never()).findTopByBranchIdOrderByStockDesc(any());
    }

    @Test
    void getTopProductsByBranch_shouldReturnEmpty_whenNoBranches() {
        when(franchiseRepository.existsById("f1")).thenReturn(Mono.just(true));
        when(branchRepository.findByFranchiseId("f1")).thenReturn(Flux.empty());

        StepVerifier.create(franchiseUseCase.getTopProductsByBranch("f1"))
                .expectNextCount(0)
                .verifyComplete();
    }
  
}


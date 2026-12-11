package com.accenture.franchises.domain.usecase;

import com.accenture.franchises.domain.exception.DomainValidationException;
import com.accenture.franchises.domain.exception.ResourceNotFoundException;
import com.accenture.franchises.domain.model.Product;
import com.accenture.franchises.domain.port.out.BranchRepositoryPort;
import com.accenture.franchises.domain.port.out.ProductRepositoryPort;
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
class ProductUseCaseTest {

    @Mock
    private ProductRepositoryPort productRepository;

    @Mock
    private BranchRepositoryPort branchRepository;


    @InjectMocks
    private ProductUseCase productUseCase;

    // Add your test methods here for ProductUseCase
    //agregar producto, stock negativo, borrar producto, actualizar stock, actualizar nombre, no encontrado).

    @Test
    void addProductToBranch_shouldSaveProduct_whenBranchExists() {
        Product saved = new Product("p1", "Producto A", "b1", 10);
        when(branchRepository.existsById("b1")).thenReturn(Mono.just(true));
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(saved));

        StepVerifier.create(productUseCase.addProductToBranch("b1", "  Producto A  ", 10))
                .expectNext(saved)
                .verifyComplete();

        verify(productRepository).save(new Product(null, "Producto A", "b1", 10));
    }

    @Test
    void addProductToBranch_shouldFailWithNotFound_whenBranchDoesNotExist() {
        when(branchRepository.existsById("b99")).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.addProductToBranch("b99", "Producto B", 5))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(productRepository, never()).save(any());
    }

    @Test
    void addProductToBranch_shouldFailWithValidation_whenNameIsBlank() {
        StepVerifier.create(productUseCase.addProductToBranch("b1", "   ", 10))
                .expectError(DomainValidationException.class)
                .verify();

        verify(branchRepository, never()).existsById(any());
        verify(productRepository, never()).save(any());
    }

    @Test
    void addProductToBranch_shouldFailWithValidation_whenStockIsNegative() {
        StepVerifier.create(productUseCase.addProductToBranch("b1", "Producto C", -5))
                .expectError(DomainValidationException.class)
                .verify();

        verify(branchRepository, never()).existsById(any());
        verify(productRepository, never()).save(any());
    }

    @Test
    void deleteProductFromBranch_shouldDeleteProduct_whenProductExists() {
        Product existing = new Product("p1", "Producto A", "b1", 10);
        when(productRepository.findByIdAndBranchId("p1", "b1")).thenReturn(Mono.just(existing));
        when(productRepository.deleteById("p1")).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.deleteProductFromBranch("b1", "p1"))
                .verifyComplete();

        verify(productRepository).deleteById("p1");
    }

    @Test
    void deleteProductFromBranch_shouldFailWithNotFound_whenProductDoesNotExist() {
        when(productRepository.findByIdAndBranchId("p99", "b1")).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.deleteProductFromBranch("b1", "p99"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(productRepository, never()).deleteById(any());
    }

    @Test
    void updateProductStock_shouldUpdateStock_whenProductExists() {
        Product existing = new Product("p1", "Producto A", "b1", 10);
        Product updated = new Product("p1", "Producto A", "b1", 20);
        when(productRepository.findByIdAndBranchId("p1", "b1")).thenReturn(Mono.just(existing));
        when(productRepository.save(updated)).thenReturn(Mono.just(updated));

        StepVerifier.create(productUseCase.updateProductStock("p1", "b1", 20))
                .expectNext(updated)
                .verifyComplete();
    }

    @Test
    void updateProductStock_shouldFailWithNotFound_whenProductDoesNotExist() {
        when(productRepository.findByIdAndBranchId("p99", "b1")).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.updateProductStock("p99", "b1", 15))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void updateProductStock_shouldFailWithValidation_whenStockIsNegative() {
        StepVerifier.create(productUseCase.updateProductStock("p1", "b1", -5))
                .expectError(DomainValidationException.class)
                .verify();

        verify(productRepository, never()).findByIdAndBranchId(any(), any());
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateProductName_shouldUpdateName_whenProductExists() {
        Product existing = new Product("p1", "Producto A", "b1", 10 );
        Product updated = new Product("p1", "Producto B", "b1", 10);
        when(productRepository.findByIdAndBranchId("p1", "b1")).thenReturn(Mono.just(existing));
        when(productRepository.save(updated)).thenReturn(Mono.just(updated));

        StepVerifier.create(productUseCase.updateProductName("p1", "b1", "  Producto B  "))
                .expectNext(updated)
                .verifyComplete();
    }

    @Test
    void updateProductName_shouldFailWithNotFound_whenProductDoesNotExist() {
        when(productRepository.findByIdAndBranchId("p99", "b1")).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.updateProductName("p99", "b1", "Producto C"))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void updateProductName_shouldFailWithValidation_whenNameIsBlank() {
        StepVerifier.create(productUseCase.updateProductName("p1", "b1", "   "))
                .expectError(DomainValidationException.class)
                .verify();

        verify(productRepository, never()).findByIdAndBranchId(any(), any());
        verify(productRepository, never()).save(any());
    }

}
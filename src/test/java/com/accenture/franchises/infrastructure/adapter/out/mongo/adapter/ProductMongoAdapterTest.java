package com.accenture.franchises.infrastructure.adapter.out.mongo.adapter;

import com.accenture.franchises.domain.model.Product;
import com.accenture.franchises.infrastructure.adapter.out.mongo.document.ProductDocument;
import com.accenture.franchises.infrastructure.adapter.out.mongo.repository.ProductMongoRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductMongoAdapterTest {

    @Mock
    private ProductMongoRepository repository;

    @InjectMocks
    private ProductMongoAdapter productMongoAdapter;

    @Test
    void save_shouldConvertAndSaveProduct() {
        Product domainInput = new Product(null, "Producto A", "b1", 10);
        ProductDocument savedDoc = new ProductDocument("p1", "Producto A", "b1", 10);

        when(repository.save(any(ProductDocument.class))).thenReturn(Mono.just(savedDoc));

        StepVerifier.create(productMongoAdapter.save(domainInput))
                .expectNext(new Product("p1", "Producto A", "b1", 10))
                .verifyComplete();

        verify(repository).save(new ProductDocument(null, "Producto A", "b1", 10));
    }

    @Test
    void findByIdAndBranchId_shouldReturnProduct_whenFound() {
        ProductDocument foundDoc = new ProductDocument("p1", "Producto A", "b1", 10);

        when(repository.findByIdAndBranchId("p1", "b1")).thenReturn(Mono.just(foundDoc));

        StepVerifier.create(productMongoAdapter.findByIdAndBranchId("p1", "b1"))
                .expectNext(new Product("p1", "Producto A", "b1", 10))
                .verifyComplete();

        verify(repository).findByIdAndBranchId("p1", "b1");
    }

    @Test
    void findFirstByBranchIdOrderByStockDesc_shouldReturnProduct_whenFound() {
        ProductDocument foundDoc = new ProductDocument("p1", "Producto A", "b1", 10);

        when(repository.findFirstByBranchIdOrderByStockDesc("b1")).thenReturn(Mono.just(foundDoc));

        StepVerifier.create(productMongoAdapter.findTopByBranchIdOrderByStockDesc("b1"))
                .expectNext(new Product("p1", "Producto A", "b1", 10))
                .verifyComplete();

        verify(repository).findFirstByBranchIdOrderByStockDesc("b1");
    }

    @Test
    void deleteById_shouldCallRepositoryDelete() {
        when(repository.deleteById("p1")).thenReturn(Mono.empty());

        StepVerifier.create(productMongoAdapter.deleteById("p1"))
                .verifyComplete();

        verify(repository).deleteById("p1");
    }

    @Test
    void findById_shouldReturnProduct_whenFound() {
        ProductDocument foundDoc = new ProductDocument("p1", "Producto A", "b1", 10);

        when(repository.findById("p1")).thenReturn(Mono.just(foundDoc));

        StepVerifier.create(productMongoAdapter.findById("p1"))
                .expectNext(new Product("p1", "Producto A", "b1", 10))
                .verifyComplete();

        verify(repository).findById("p1");
    }
    
}
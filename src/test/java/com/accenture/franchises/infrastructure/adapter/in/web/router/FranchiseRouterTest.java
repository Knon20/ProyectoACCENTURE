package com.accenture.franchises.infrastructure.adapter.in.web.router;

import com.accenture.franchises.domain.exception.ResourceNotFoundException;
import com.accenture.franchises.domain.model.Branch;
import com.accenture.franchises.domain.model.BranchTopProduct;
import com.accenture.franchises.domain.model.Franchise;
import com.accenture.franchises.domain.model.Product;
import com.accenture.franchises.domain.usecase.BranchUseCase;
import com.accenture.franchises.domain.usecase.FranchiseUseCase;
import com.accenture.franchises.domain.usecase.ProductUseCase;
import com.accenture.franchises.infrastructure.adapter.in.web.dto.CreateProductRequest;
import com.accenture.franchises.infrastructure.adapter.in.web.dto.NameRequest;
import com.accenture.franchises.infrastructure.adapter.in.web.dto.UpdateStockRequest;
import com.accenture.franchises.infrastructure.adapter.in.web.error.GlobalErrorFilter;
import com.accenture.franchises.infrastructure.adapter.in.web.handler.FranchiseHandler;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseRouterTest {

    @Mock
    private FranchiseUseCase franchiseUseCase;

    @Mock
    private BranchUseCase branchUseCase;

    @Mock
    private ProductUseCase productUseCase;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        FranchiseHandler handler = new FranchiseHandler(franchiseUseCase, branchUseCase, productUseCase, validator);
        GlobalErrorFilter errorFilter = new GlobalErrorFilter();
        RouterFunction<ServerResponse> router = new FranchiseRouter().routes(handler, errorFilter);
        this.webTestClient = WebTestClient.bindToRouterFunction(router).build();
    }

    @Test
    void createFranchise_shouldReturn201_whenRequestIsValid() {
        when(franchiseUseCase.createFranchise("KFC"))
                .thenReturn(Mono.just(new Franchise("f1", "KFC")));

        webTestClient.post()
                .uri("/api/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new NameRequest("KFC"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("f1")
                .jsonPath("$.name").isEqualTo("KFC");
    }

    @Test
    void createFranchise_shouldReturn400_whenNameIsBlank() {
        webTestClient.post()
                .uri("/api/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new NameRequest("   "))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    void getTopProducts_shouldReturn404_whenFranchiseNotFound() {
        when(franchiseUseCase.getTopProductsByBranch("f99"))
                .thenReturn(Flux.error(new ResourceNotFoundException("Franchise not found: f99")));

        webTestClient.get()
                .uri("/api/franchises/f99/top-products")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404);
    }

    @Test
    void updateFranchiseName_shouldReturn200_whenRequestIsValid() {
        when(franchiseUseCase.updateFranchiseName("f1", "New Name"))
                .thenReturn(Mono.just(new Franchise("f1", "New Name")));

        webTestClient.patch()
                .uri("/api/franchises/f1/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new NameRequest("New Name"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("f1")
                .jsonPath("$.name").isEqualTo("New Name");
    }

    @Test
    void addBranch_shouldReturn201_whenRequestIsValid() {
        when(branchUseCase.addBranchToFranchise("f1", "New Branch"))
                .thenReturn(Mono.just(new Branch("b1", "New Branch", "f1")));

        webTestClient.post()
                .uri("/api/franchises/f1/branches")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new NameRequest("New Branch"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("b1")
                .jsonPath("$.name").isEqualTo("New Branch")
                .jsonPath("$.franchiseId").isEqualTo("f1");
    }

    @Test
    void updateBranchName_shouldReturn200_whenRequestIsValid() {
        when(branchUseCase.updateBranchName("b1", "Updated Branch"))
                .thenReturn(Mono.just(new Branch("b1", "Updated Branch", "f1")));

        webTestClient.patch()
                .uri("/api/branches/b1/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new NameRequest("Updated Branch"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("b1")
                .jsonPath("$.name").isEqualTo("Updated Branch")
                .jsonPath("$.franchiseId").isEqualTo("f1");
    }

    @Test
    void addProduct_shouldReturn201_whenRequestIsValid() {
        when(productUseCase.addProductToBranch("b1", "New Product", 10))
                .thenReturn(Mono.just(new Product("p1", "New Product", "b1", 10)));

        webTestClient.post()
                .uri("/api/branches/b1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateProductRequest("New Product", 10))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("p1")
                .jsonPath("$.name").isEqualTo("New Product")
                .jsonPath("$.branchId").isEqualTo("b1")
                .jsonPath("$.stock").isEqualTo(10);
    }

    @Test
    void updateProductStock_shouldReturn200_whenRequestIsValid() {
        when(productUseCase.updateProductStock("p1", "b1", 20))
                .thenReturn(Mono.just(new Product("p1", "Product A", "b1", 20)));

        webTestClient.patch()
                .uri("/api/branches/b1/products/p1/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new UpdateStockRequest(20))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("p1")
                .jsonPath("$.name").isEqualTo("Product A")
                .jsonPath("$.branchId").isEqualTo("b1")
                .jsonPath("$.stock").isEqualTo(20);
    }

    @Test
    void updateProductName_shouldReturn200_whenRequestIsValid() {
        when(productUseCase.updateProductName("p1", "b1", "Updated Product"))
                .thenReturn(Mono.just(new Product("p1", "Updated Product", "b1", 10)));

        webTestClient.patch()
                .uri("/api/branches/b1/products/p1/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new NameRequest("Updated Product"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("p1")
                .jsonPath("$.name").isEqualTo("Updated Product")
                .jsonPath("$.branchId").isEqualTo("b1")
                .jsonPath("$.stock").isEqualTo(10);
    }

    @Test
    void getTopProductsByBranch_shouldReturn200_whenRequestIsValid() {
        BranchTopProduct topProduct1 = new BranchTopProduct("b1", "Branch 1", new Product("p1", "Product A", "b1", 50));
        BranchTopProduct topProduct2 = new BranchTopProduct("b2", "Branch 2", new Product("p2", "Product B", "b2", 30));

        when(franchiseUseCase.getTopProductsByBranch("f1"))
                .thenReturn(Flux.just(topProduct1, topProduct2));

        webTestClient.get()
                .uri("/api/franchises/f1/top-products")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].branchId").isEqualTo("b1")
                .jsonPath("$[0].branchName").isEqualTo("Branch 1")
                .jsonPath("$[0].product.id").isEqualTo("p1")
                .jsonPath("$[0].product.name").isEqualTo("Product A")
                .jsonPath("$[0].product.branchId").isEqualTo("b1")
                .jsonPath("$[0].product.stock").isEqualTo(50)
                .jsonPath("$[1].branchId").isEqualTo("b2")
                .jsonPath("$[1].branchName").isEqualTo("Branch 2")
                .jsonPath("$[1].product.id").isEqualTo("p2")
                .jsonPath("$[1].product.name").isEqualTo("Product B")
                .jsonPath("$[1].product.branchId").isEqualTo("b2")
                .jsonPath("$[1].product.stock").isEqualTo(30);
    }

    @Test
    void deleteProduct_shouldReturn204_whenRequestIsValid() {
        when(productUseCase.deleteProductFromBranch("b1", "p1"))
                .thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/api/branches/b1/products/p1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void deleteProduct_shouldReturn404_whenProductNotFound() {
        when(productUseCase.deleteProductFromBranch("b1", "p99"))
                .thenReturn(Mono.error(new ResourceNotFoundException("Product not found in the specified branch: p99")));

        webTestClient.delete()
                .uri("/api/branches/b1/products/p99")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404);
    }

    @Test
    void updateProductStock_shouldReturn400_whenStockIsNegative() {
        webTestClient.patch()
                .uri("/api/branches/b1/products/p1/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new UpdateStockRequest(-5))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    void updateProductName_shouldReturn400_whenNameIsBlank() {
        webTestClient.patch()
                .uri("/api/branches/b1/products/p1/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new NameRequest("   "))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    void addProduct_shouldReturn400_whenStockIsNegative() {
        webTestClient.post()
                .uri("/api/branches/b1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateProductRequest("New Product", -10))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    void addProduct_shouldReturn400_whenNameIsBlank() {
        webTestClient.post()
                .uri("/api/branches/b1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateProductRequest("   ", 10))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    void updateFranchiseName_shouldReturn400_whenNameIsBlank() {
        webTestClient.patch()
                .uri("/api/franchises/f1/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new NameRequest("   "))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    void updateBranchName_shouldReturn400_whenNameIsBlank() {
        webTestClient.patch()
                .uri("/api/branches/b1/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new NameRequest("   "))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    void updateFranchiseName_shouldReturn404_whenFranchiseNotFound() {
        when(franchiseUseCase.updateFranchiseName("f99", "New Name"))
                .thenReturn(Mono.error(new ResourceNotFoundException("Franchise not found: f99")));

        webTestClient.patch()
                .uri("/api/franchises/f99/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new NameRequest("New Name"))
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404);
    }

    @Test
    void updateBranchName_shouldReturn404_whenBranchNotFound() {
        when(branchUseCase.updateBranchName("b99", "New Name"))
                .thenReturn(Mono.error(new ResourceNotFoundException("Branch not found: b99")));

        webTestClient.patch()
                .uri("/api/branches/b99/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new NameRequest("New Name"))
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404);
    }

    @Test
    void statusEndpoint_shouldReturn200_whenServiceIsUp() {
        webTestClient.get()
                .uri("/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP")
                .jsonPath("$.service").isEqualTo("franchises-api");
    }

    @Test
    void pingEndpoint_shouldReturn200_whenServiceIsUp() {
        webTestClient.get()
                .uri("/ping")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.message").isEqualTo("pong");
    }
    
}
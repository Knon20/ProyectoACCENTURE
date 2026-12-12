package com.accenture.franchises.infrastructure.adapter.in.web.handler;

import com.accenture.franchises.domain.exception.DomainValidationException;
import com.accenture.franchises.domain.usecase.BranchUseCase;
import com.accenture.franchises.domain.usecase.FranchiseUseCase;
import com.accenture.franchises.domain.usecase.ProductUseCase;
import com.accenture.franchises.infrastructure.adapter.in.web.dto.*;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class FranchiseHandler {

    private final FranchiseUseCase franchiseUseCase;
    private final BranchUseCase branchUseCase;
    private final ProductUseCase productUseCase;
    private final Validator validator;

    public FranchiseHandler(FranchiseUseCase franchiseUseCase,
                            BranchUseCase branchUseCase,
                            ProductUseCase productUseCase,
                            Validator validator) {
        this.franchiseUseCase = franchiseUseCase;
        this.branchUseCase = branchUseCase;
        this.productUseCase = productUseCase;
        this.validator = validator;
    }

    public Mono<ServerResponse> createFranchise(ServerRequest request) {
        return readAndValidate(request, NameRequest.class)
                .flatMap(dto -> franchiseUseCase.createFranchise(dto.name()))
                .map(FranchiseResponse::from)
                .flatMap(res -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(res));
    }

    public Mono<ServerResponse> deleteProduct(ServerRequest request) {
        String branchId = request.pathVariable("branchId");
        String productId = request.pathVariable("productId");

        return productUseCase.deleteProductFromBranch(branchId, productId)
                .then(ServerResponse.noContent().build());
    }

    public Mono<ServerResponse> getTopProductsByBranch(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");

        return franchiseUseCase.getTopProductsByBranch(franchiseId)
                .map(BranchTopProductResponse::from)
                .collectList()
                .flatMap(list -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(list));
    }

    public Mono<ServerResponse> updateFranchiseName(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        return readAndValidate(request, NameRequest.class)
                .flatMap(dto -> franchiseUseCase.updateFranchiseName(franchiseId, dto.name()))
                .map(FranchiseResponse::from)
                .flatMap(res -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(res));
    }

    public Mono<ServerResponse> addBranch(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        return readAndValidate(request, NameRequest.class)
                .flatMap(dto -> branchUseCase.addBranchToFranchise(franchiseId, dto.name()))
                .map(BranchResponse::from)
                .flatMap(res -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(res));
    }

    public Mono<ServerResponse> updateBranchName(ServerRequest request) {
        String branchId = request.pathVariable("branchId");
        return readAndValidate(request, NameRequest.class)
                .flatMap(dto -> branchUseCase.updateBranchName(branchId, dto.name()))
                .map(BranchResponse::from)
                .flatMap(res -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(res));
    }

    public Mono<ServerResponse> addProduct(ServerRequest request) {
        String branchId = request.pathVariable("branchId");
        return readAndValidate(request, CreateProductRequest.class)
                .flatMap(dto -> productUseCase.addProductToBranch(branchId, dto.name(), dto.stock()))
                .map(ProductResponse::from)
                .flatMap(res -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(res));
    }

    public Mono<ServerResponse> updateProductStock(ServerRequest request) {
        String branchId = request.pathVariable("branchId");
        String productId = request.pathVariable("productId");
        return readAndValidate(request, UpdateStockRequest.class)
                .flatMap(dto -> productUseCase.updateProductStock(productId, branchId, dto.stock()))
                .map(ProductResponse::from)
                .flatMap(res -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(res));
    }

    public Mono<ServerResponse> updateProductName(ServerRequest request) {
        String branchId = request.pathVariable("branchId");
        String productId = request.pathVariable("productId");
        return readAndValidate(request, NameRequest.class)
                .flatMap(dto -> productUseCase.updateProductName(productId, branchId, dto.name()))
                .map(ProductResponse::from)
                .flatMap(res -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(res));
    }

    private <T> Mono<T> readAndValidate(ServerRequest request, Class<T> bodyClass) {
    return request.bodyToMono(bodyClass)
        .switchIfEmpty(Mono.error(new DomainValidationException("Request body is required")))
        .flatMap(body -> {
            Set<ConstraintViolation<T>> violations = validator.validate(body);
            if (!violations.isEmpty()) {
                String message = violations.stream()
                        .map(ConstraintViolation::getMessage)
                        .collect(Collectors.joining(", "));
                return Mono.error(new DomainValidationException(message));
            }
            return Mono.just(body);
        });
    }
}
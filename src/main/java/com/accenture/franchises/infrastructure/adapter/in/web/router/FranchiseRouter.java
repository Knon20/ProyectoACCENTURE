package com.accenture.franchises.infrastructure.adapter.in.web.router;

import com.accenture.franchises.infrastructure.adapter.in.web.error.GlobalErrorFilter;
import com.accenture.franchises.infrastructure.adapter.in.web.handler.FranchiseHandler;

import java.time.Instant;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class FranchiseRouter {

    @Bean
    public RouterFunction<ServerResponse> routes(FranchiseHandler handler,
                                                 GlobalErrorFilter errorFilter) {
        return RouterFunctions.route()
                .path("/api", builder -> builder
                        .POST("/franchises", handler::createFranchise)
                        .PATCH("/franchises/{franchiseId}/name", handler::updateFranchiseName)
                        .GET("/franchises/{franchiseId}/top-products", handler::getTopProductsByBranch)
                        .POST("/franchises/{franchiseId}/branches", handler::addBranch)
                        .PATCH("/branches/{branchId}/name", handler::updateBranchName)
                        .POST("/branches/{branchId}/products", handler::addProduct)
                        .DELETE("/branches/{branchId}/products/{productId}", handler::deleteProduct)
                        .PATCH("/branches/{branchId}/products/{productId}/stock", handler::updateProductStock)
                        .PATCH("/branches/{branchId}/products/{productId}/name", handler::updateProductName)
                )
                .GET("/health", request -> ServerResponse.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of(
                            "status", "UP",
                            "service", "franchises-api",
                            "timestamp", Instant.now().toString()
                    )))
                .GET("/ping", request -> ServerResponse.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("message", "pong")))
                .filter(errorFilter::handle)
                .build();
    }
}
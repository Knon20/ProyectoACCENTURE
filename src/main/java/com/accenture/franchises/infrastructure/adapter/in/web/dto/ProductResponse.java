package com.accenture.franchises.infrastructure.adapter.in.web.dto;

import com.accenture.franchises.domain.model.Product;

public record ProductResponse(
        String id,
        String name,
        String branchId,
        Integer stock
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.id(), product.name(), product.branchId(), product.stock());
    }    
}

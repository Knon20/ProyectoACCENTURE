package com.accenture.franchises.infrastructure.adapter.in.web.dto;

import com.accenture.franchises.domain.model.BranchTopProduct;

public record BranchTopProductResponse(
        String branchId,
        String branchName,
        ProductResponse product
) {
    public static BranchTopProductResponse from(BranchTopProduct top) {
        return new BranchTopProductResponse(top.branchId(), top.branchName(), ProductResponse.from(top.product()));
    }
        
}

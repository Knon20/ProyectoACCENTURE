package com.accenture.franchises.infrastructure.adapter.in.web.dto;

import com.accenture.franchises.domain.model.Franchise;

public record FranchiseResponse(
        String id,
        String name
) {
    public static FranchiseResponse from(Franchise franchise) {
        return new FranchiseResponse(franchise.id(), franchise.name());
    }
}
package com.accenture.franchises.infrastructure.adapter.in.web.dto;

import com.accenture.franchises.domain.model.Branch;

public record BranchResponse(
        String id,
        String name,
        String franchiseId
) {
    public static BranchResponse from(Branch branch) {
        return new BranchResponse(branch.id(), branch.name(), branch.franchiseId());
    }
}
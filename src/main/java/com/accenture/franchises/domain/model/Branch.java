package com.accenture.franchises.domain.model;

public record Branch(
    String id,
    String name,
    String franchiseId
) {
    
    public Branch withName(String newName) {
        return new Branch(this.id, newName, this.franchiseId);
    }
}

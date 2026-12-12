package com.accenture.franchises.domain.model;

public record Franchise(
    String id,
    String name
) {
    
    public Franchise withName(String newName) {
        return new Franchise(this.id, newName);
    }
}

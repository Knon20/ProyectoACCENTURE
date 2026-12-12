package com.accenture.franchises.domain.model;

public record Product(
    String id,
    String name,
    String branchId,
    Integer stock
) {
    
    public Product withName(String newName) {
        return new Product(this.id, newName, this.branchId, this.stock);
    }

    public Product withStock(Integer newStock) {
        return new Product(this.id, this.name, this.branchId, newStock);
    }
}

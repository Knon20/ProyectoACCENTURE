package com.accenture.franchises.infrastructure.adapter.out.mongo.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "products")
@CompoundIndex(name = "idx_branch_stock_desc", def = "{'branchId': 1, 'stock': -1}")
public record ProductDocument(
        @Id String id,
        String name,
        String branchId,
        Integer stock
) {
}
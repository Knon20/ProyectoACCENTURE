package com.accenture.franchises.infrastructure.adapter.out.mongo.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "branches")
public record BranchDocument(
        @Id String id,
        String name,
        @Indexed String franchiseId
) {
}

package com.accenture.franchises.infrastructure.adapter.out.mongo.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "franchises")
@CompoundIndex(name = "idx_name", def = "{'name': 1}")
public record FranchiseDocument(
        @Id String id,
        String name
) {
}
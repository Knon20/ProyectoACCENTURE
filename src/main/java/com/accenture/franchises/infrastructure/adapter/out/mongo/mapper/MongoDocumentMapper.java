package com.accenture.franchises.infrastructure.adapter.out.mongo.mapper;

import com.accenture.franchises.domain.model.Branch;
import com.accenture.franchises.domain.model.Franchise;
import com.accenture.franchises.domain.model.Product;
import com.accenture.franchises.infrastructure.adapter.out.mongo.document.BranchDocument;
import com.accenture.franchises.infrastructure.adapter.out.mongo.document.FranchiseDocument;
import com.accenture.franchises.infrastructure.adapter.out.mongo.document.ProductDocument;

public final class MongoDocumentMapper {

    private MongoDocumentMapper() {
    }

    public static FranchiseDocument toDocument(Franchise domain) {
        return new FranchiseDocument(domain.id(), domain.name());
    }

    public static Franchise toDomain(FranchiseDocument doc) {
        return new Franchise(doc.id(), doc.name());
    }

    public static BranchDocument toDocument(Branch domain) {
        return new BranchDocument(domain.id(), domain.name(), domain.franchiseId());
    }

    public static Branch toDomain(BranchDocument doc) {
        return new Branch(doc.id(), doc.name(), doc.franchiseId());
    }

    public static ProductDocument toDocument(Product domain) {
        return new ProductDocument(domain.id(), domain.name(), domain.branchId(), domain.stock());
    }

    public static Product toDomain(ProductDocument doc) {
        return new Product(doc.id(), doc.name(), doc.branchId(), doc.stock());
    }

}
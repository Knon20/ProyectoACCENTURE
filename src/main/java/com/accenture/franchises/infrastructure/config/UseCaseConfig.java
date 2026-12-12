package com.accenture.franchises.infrastructure.config;

import com.accenture.franchises.domain.port.out.BranchRepositoryPort;
import com.accenture.franchises.domain.port.out.FranchiseRepositoryPort;
import com.accenture.franchises.domain.port.out.ProductRepositoryPort;
import com.accenture.franchises.domain.usecase.BranchUseCase;
import com.accenture.franchises.domain.usecase.FranchiseUseCase;
import com.accenture.franchises.domain.usecase.ProductUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public FranchiseUseCase franchiseUseCase(FranchiseRepositoryPort franchiseRepository,
                                             BranchRepositoryPort branchRepository,
                                             ProductRepositoryPort productRepository) {
        return new FranchiseUseCase(franchiseRepository, branchRepository, productRepository);
    }

    @Bean
    public BranchUseCase branchUseCase(BranchRepositoryPort branchRepository,
                                       FranchiseRepositoryPort franchiseRepository) {
        return new BranchUseCase(branchRepository, franchiseRepository);
    }

    @Bean
    public ProductUseCase productUseCase(ProductRepositoryPort productRepository, 
                                         BranchRepositoryPort branchRepository) {
        return new ProductUseCase(productRepository, branchRepository);
    }

}
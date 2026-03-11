package com.accenture.franchise.infrastructure.persistence.mapper;

import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.infrastructure.persistence.entity.ProductEntity;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ProductMapper {

    public Product toDomain(ProductEntity entity) {
        return Product.builder()
                .id(entity.getId())
                .name(entity.getName())
                .stock(entity.getStock())
                .branchId(entity.getBranchId())
                .build();
    }

    public ProductEntity toEntity(Product domain) {
        return ProductEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .stock(domain.getStock())
                .branchId(domain.getBranchId())
                .build();
    }
}

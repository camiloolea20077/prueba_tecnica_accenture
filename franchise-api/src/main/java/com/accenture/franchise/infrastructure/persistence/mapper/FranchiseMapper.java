package com.accenture.franchise.infrastructure.persistence.mapper;

import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.infrastructure.persistence.entity.FranchiseEntity;
import lombok.experimental.UtilityClass;

@UtilityClass
public class FranchiseMapper {

    public Franchise toDomain(FranchiseEntity entity) {
        return Franchise.builder()
                .id(entity.getId())
                .name(entity.getName())
                .build();
    }

    public FranchiseEntity toEntity(Franchise domain) {
        return FranchiseEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .build();
    }
}

package com.accenture.franchise.infrastructure.persistence.mapper;

import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.infrastructure.persistence.entity.BranchEntity;
import lombok.experimental.UtilityClass;

@UtilityClass
public class BranchMapper {

    public Branch toDomain(BranchEntity entity) {
        return Branch.builder()
                .id(entity.getId())
                .name(entity.getName())
                .franchiseId(entity.getFranchiseId())
                .build();
    }

    public BranchEntity toEntity(Branch domain) {
        return BranchEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .franchiseId(domain.getFranchiseId())
                .build();
    }
}

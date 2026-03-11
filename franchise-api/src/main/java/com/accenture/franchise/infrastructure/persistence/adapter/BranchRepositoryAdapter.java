package com.accenture.franchise.infrastructure.persistence.adapter;

import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.repository.BranchRepository;
import com.accenture.franchise.infrastructure.persistence.mapper.BranchMapper;
import com.accenture.franchise.infrastructure.persistence.repository.BranchR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class BranchRepositoryAdapter implements BranchRepository {

    private final BranchR2dbcRepository r2dbcRepository;

    @Override
    public Mono<Branch> save(Branch branch) {
        return r2dbcRepository.save(BranchMapper.toEntity(branch))
                .map(BranchMapper::toDomain);
    }

    @Override
    public Mono<Branch> findById(Long id) {
        return r2dbcRepository.findById(id)
                .map(BranchMapper::toDomain);
    }

    @Override
    public Flux<Branch> findByFranchiseId(Long franchiseId) {
        return r2dbcRepository.findByFranchiseId(franchiseId)
                .map(BranchMapper::toDomain);
    }

    @Override
    public Mono<Branch> updateName(Long id, String newName) {
        return r2dbcRepository.updateNameById(id, newName)
                .then(r2dbcRepository.findById(id))
                .map(BranchMapper::toDomain);
    }

    @Override
    public Mono<Boolean> existsById(Long id) {
        return r2dbcRepository.existsById(id);
    }
}

package com.accenture.franchise.domain.repository;

import com.accenture.franchise.domain.model.Branch;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BranchRepository {

    Mono<Branch> save(Branch branch);

    Mono<Branch> findById(Long id);

    Flux<Branch> findByFranchiseId(Long franchiseId);

    Mono<Branch> updateName(Long id, String newName);

    Mono<Boolean> existsById(Long id);
}

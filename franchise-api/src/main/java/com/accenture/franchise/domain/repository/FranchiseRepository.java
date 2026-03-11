package com.accenture.franchise.domain.repository;

import com.accenture.franchise.domain.model.Franchise;
import reactor.core.publisher.Mono;

public interface FranchiseRepository {

    Mono<Franchise> save(Franchise franchise);

    Mono<Franchise> findById(Long id);

    Mono<Franchise> updateName(Long id, String newName);

    Mono<Boolean> existsById(Long id);
}

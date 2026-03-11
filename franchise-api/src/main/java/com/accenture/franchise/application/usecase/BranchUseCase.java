package com.accenture.franchise.application.usecase;

import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.repository.BranchRepository;
import com.accenture.franchise.domain.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class BranchUseCase {

    private final BranchRepository branchRepository;
    private final FranchiseRepository franchiseRepository;

    public Mono<Branch> addBranchToFranchise(Long franchiseId, String name) {
        log.info("Adding branch '{}' to franchise: {}", name, franchiseId);
        return franchiseRepository.existsById(franchiseId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Franchise not found with id: " + franchiseId));
                    }
                    Branch branch = Branch.builder()
                            .name(name)
                            .franchiseId(franchiseId)
                            .build();
                    return branchRepository.save(branch);
                });
    }

    public Mono<Branch> updateBranchName(Long branchId, String newName) {
        log.info("Updating branch {} name to: {}", branchId, newName);
        return branchRepository.existsById(branchId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Branch not found with id: " + branchId));
                    }
                    return branchRepository.updateName(branchId, newName);
                });
    }
}

package com.accenture.franchise.application.usecase;

import com.accenture.franchise.application.dto.response.TopProductResponse;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.repository.BranchRepository;
import com.accenture.franchise.domain.repository.FranchiseRepository;
import com.accenture.franchise.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class FranchiseUseCase {

    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;

    public Mono<Franchise> createFranchise(String name) {
        log.info("Creating franchise with name: {}", name);
        Franchise franchise = Franchise.builder().name(name).build();
        return franchiseRepository.save(franchise);
    }

    public Mono<Franchise> updateFranchiseName(Long franchiseId, String newName) {
        log.info("Updating franchise {} name to: {}", franchiseId, newName);
        return franchiseRepository.existsById(franchiseId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Franchise not found with id: " + franchiseId));
                    }
                    return franchiseRepository.updateName(franchiseId, newName);
                });
    }

    public Flux<TopProductResponse> getTopProductPerBranch(Long franchiseId) {
        log.info("Getting top stock product per branch for franchise: {}", franchiseId);
        return franchiseRepository.existsById(franchiseId)
                .flatMapMany(exists -> {
                    if (!exists) {
                        return Flux.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Franchise not found with id: " + franchiseId));
                    }
                    return branchRepository.findByFranchiseId(franchiseId)
                            .flatMap(branch ->
                                    productRepository.findTopStockByBranchId(branch.getId())
                                            .map(product -> TopProductResponse.builder()
                                                    .branchId(branch.getId())
                                                    .branchName(branch.getName())
                                                    .productId(product.getId())
                                                    .productName(product.getName())
                                                    .stock(product.getStock())
                                                    .build())
                            );
                });
    }
}

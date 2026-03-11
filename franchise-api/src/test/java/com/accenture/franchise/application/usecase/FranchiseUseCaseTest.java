package com.accenture.franchise.application.usecase;

import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.repository.BranchRepository;
import com.accenture.franchise.domain.repository.FranchiseRepository;
import com.accenture.franchise.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private FranchiseUseCase franchiseUseCase;

    private Franchise sampleFranchise;
    private Branch sampleBranch;
    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleFranchise = Franchise.builder().id(1L).name("Franchise A").build();
        sampleBranch = Branch.builder().id(1L).name("Branch Norte").franchiseId(1L).build();
        sampleProduct = Product.builder().id(1L).name("Product X").stock(100).branchId(1L).build();
    }

    @Test
    @DisplayName("Should create a franchise successfully")
    void shouldCreateFranchise() {
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(sampleFranchise));

        StepVerifier.create(franchiseUseCase.createFranchise("Franchise A"))
                .expectNextMatches(f -> f.getId().equals(1L) && f.getName().equals("Franchise A"))
                .verifyComplete();

        verify(franchiseRepository, times(1)).save(any(Franchise.class));
    }

    @Test
    @DisplayName("Should update franchise name when franchise exists")
    void shouldUpdateFranchiseName() {
        Franchise updated = Franchise.builder().id(1L).name("New Name").build();

        when(franchiseRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(franchiseRepository.updateName(1L, "New Name")).thenReturn(Mono.just(updated));

        StepVerifier.create(franchiseUseCase.updateFranchiseName(1L, "New Name"))
                .expectNextMatches(f -> f.getName().equals("New Name"))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw NOT_FOUND when updating name of nonexistent franchise")
    void shouldFailUpdateNameWhenFranchiseNotFound() {
        when(franchiseRepository.existsById(99L)).thenReturn(Mono.just(false));

        StepVerifier.create(franchiseUseCase.updateFranchiseName(99L, "Whatever"))
                .expectError(ResponseStatusException.class)
                .verify();
    }

    @Test
    @DisplayName("Should return top product per branch for a given franchise")
    void shouldReturnTopProductPerBranch() {
        when(franchiseRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(branchRepository.findByFranchiseId(1L)).thenReturn(Flux.just(sampleBranch));
        when(productRepository.findTopStockByBranchId(1L)).thenReturn(Mono.just(sampleProduct));

        StepVerifier.create(franchiseUseCase.getTopProductPerBranch(1L))
                .expectNextMatches(response ->
                        response.getBranchId().equals(1L) &&
                        response.getProductName().equals("Product X") &&
                        response.getStock().equals(100))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return empty when franchise has no branches")
    void shouldReturnEmptyWhenNoBranches() {
        when(franchiseRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(branchRepository.findByFranchiseId(1L)).thenReturn(Flux.empty());

        StepVerifier.create(franchiseUseCase.getTopProductPerBranch(1L))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw NOT_FOUND when franchise does not exist for top products query")
    void shouldFailTopProductsWhenFranchiseNotFound() {
        when(franchiseRepository.existsById(99L)).thenReturn(Mono.just(false));

        StepVerifier.create(franchiseUseCase.getTopProductPerBranch(99L))
                .expectError(ResponseStatusException.class)
                .verify();
    }
}

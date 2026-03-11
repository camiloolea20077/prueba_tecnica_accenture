package com.accenture.franchise.application.usecase;

import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.repository.BranchRepository;
import com.accenture.franchise.domain.repository.FranchiseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BranchUseCaseTest {

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private BranchUseCase branchUseCase;

    private Branch sampleBranch;

    @BeforeEach
    void setUp() {
        sampleBranch = Branch.builder()
                .id(1L)
                .name("Sucursal Norte")
                .franchiseId(1L)
                .build();
    }

    @Test
    @DisplayName("Should add branch to an existing franchise")
    void shouldAddBranchToFranchise() {
        when(franchiseRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(branchRepository.save(any(Branch.class))).thenReturn(Mono.just(sampleBranch));

        StepVerifier.create(branchUseCase.addBranchToFranchise(1L, "Sucursal Norte"))
                .expectNextMatches(b -> b.getName().equals("Sucursal Norte") && b.getFranchiseId().equals(1L))
                .verifyComplete();

        verify(branchRepository, times(1)).save(any(Branch.class));
    }

    @Test
    @DisplayName("Should throw NOT_FOUND when franchise does not exist")
    void shouldFailAddBranchWhenFranchiseNotFound() {
        when(franchiseRepository.existsById(99L)).thenReturn(Mono.just(false));

        StepVerifier.create(branchUseCase.addBranchToFranchise(99L, "Sucursal Sur"))
                .expectError(ResponseStatusException.class)
                .verify();

        verify(branchRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should update branch name when branch exists")
    void shouldUpdateBranchName() {
        Branch updated = Branch.builder().id(1L).name("Sucursal Centro").franchiseId(1L).build();

        when(branchRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(branchRepository.updateName(1L, "Sucursal Centro")).thenReturn(Mono.just(updated));

        StepVerifier.create(branchUseCase.updateBranchName(1L, "Sucursal Centro"))
                .expectNextMatches(b -> b.getName().equals("Sucursal Centro"))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw NOT_FOUND when updating name of nonexistent branch")
    void shouldFailUpdateNameWhenBranchNotFound() {
        when(branchRepository.existsById(99L)).thenReturn(Mono.just(false));

        StepVerifier.create(branchUseCase.updateBranchName(99L, "Whatever"))
                .expectError(ResponseStatusException.class)
                .verify();
    }
}

package com.accenture.franchise.presentation.controller;

import com.accenture.franchise.application.dto.request.*;
import com.accenture.franchise.application.dto.response.TopProductResponse;
import com.accenture.franchise.application.usecase.BranchUseCase;
import com.accenture.franchise.application.usecase.FranchiseUseCase;
import com.accenture.franchise.application.usecase.ProductUseCase;
import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.model.Product;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/franchises")
@RequiredArgsConstructor
public class FranchiseController {

    private final FranchiseUseCase franchiseUseCase;
    private final BranchUseCase branchUseCase;
    private final ProductUseCase productUseCase;

    // ─── Franchise endpoints ───────────────────────────────────────────────────

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Franchise> createFranchise(@Valid @RequestBody CreateFranchiseRequest request) {
        return franchiseUseCase.createFranchise(request.getName());
    }

    @PatchMapping("/{franchiseId}/name")
    public Mono<Franchise> updateFranchiseName(
            @PathVariable Long franchiseId,
            @Valid @RequestBody UpdateNameRequest request) {
        return franchiseUseCase.updateFranchiseName(franchiseId, request.getName());
    }

    @GetMapping("/{franchiseId}/top-products")
    public Flux<TopProductResponse> getTopProductPerBranch(@PathVariable Long franchiseId) {
        return franchiseUseCase.getTopProductPerBranch(franchiseId);
    }

    // ─── Branch endpoints ──────────────────────────────────────────────────────

    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Branch> addBranch(
            @PathVariable Long franchiseId,
            @Valid @RequestBody CreateBranchRequest request) {
        return branchUseCase.addBranchToFranchise(franchiseId, request.getName());
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/name")
    public Mono<Branch> updateBranchName(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @Valid @RequestBody UpdateNameRequest request) {
        return branchUseCase.updateBranchName(branchId, request.getName());
    }

    // ─── Product endpoints ─────────────────────────────────────────────────────

    @PostMapping("/{franchiseId}/branches/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Product> addProduct(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @Valid @RequestBody CreateProductRequest request) {
        return productUseCase.addProductToBranch(branchId, request.getName(), request.getStock());
    }

    @DeleteMapping("/{franchiseId}/branches/{branchId}/products/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteProduct(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @PathVariable Long productId) {
        return productUseCase.deleteProduct(productId);
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/stock")
    public Mono<Product> updateProductStock(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateStockRequest request) {
        return productUseCase.updateStock(productId, request.getStock());
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/name")
    public Mono<Product> updateProductName(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateNameRequest request) {
        return productUseCase.updateProductName(productId, request.getName());
    }
}

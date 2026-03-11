package com.accenture.franchise.application.usecase;

import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.repository.BranchRepository;
import com.accenture.franchise.domain.repository.ProductRepository;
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
class ProductUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private ProductUseCase productUseCase;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L)
                .name("Laptop")
                .stock(50)
                .branchId(1L)
                .build();
    }

    @Test
    @DisplayName("Should add product to a branch when branch exists")
    void shouldAddProductToBranch() {
        when(branchRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(sampleProduct));

        StepVerifier.create(productUseCase.addProductToBranch(1L, "Laptop", 50))
                .expectNextMatches(p -> p.getName().equals("Laptop") && p.getStock().equals(50))
                .verifyComplete();

        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw NOT_FOUND when branch does not exist")
    void shouldFailAddProductWhenBranchNotFound() {
        when(branchRepository.existsById(99L)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.addProductToBranch(99L, "Laptop", 50))
                .expectError(ResponseStatusException.class)
                .verify();

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should update product stock successfully")
    void shouldUpdateStock() {
        Product updated = Product.builder().id(1L).name("Laptop").stock(200).branchId(1L).build();

        when(productRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(productRepository.updateStock(1L, 200)).thenReturn(Mono.just(updated));

        StepVerifier.create(productUseCase.updateStock(1L, 200))
                .expectNextMatches(p -> p.getStock().equals(200))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw NOT_FOUND when updating stock of nonexistent product")
    void shouldFailUpdateStockWhenProductNotFound() {
        when(productRepository.existsById(99L)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.updateStock(99L, 10))
                .expectError(ResponseStatusException.class)
                .verify();
    }

    @Test
    @DisplayName("Should delete product when it exists")
    void shouldDeleteProduct() {
        when(productRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(productRepository.deleteById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.deleteProduct(1L))
                .verifyComplete();

        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw NOT_FOUND when deleting nonexistent product")
    void shouldFailDeleteWhenProductNotFound() {
        when(productRepository.existsById(99L)).thenReturn(Mono.just(false));

        StepVerifier.create(productUseCase.deleteProduct(99L))
                .expectError(ResponseStatusException.class)
                .verify();

        verify(productRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should update product name successfully")
    void shouldUpdateProductName() {
        Product updated = Product.builder().id(1L).name("Gaming Laptop").stock(50).branchId(1L).build();

        when(productRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(productRepository.updateName(1L, "Gaming Laptop")).thenReturn(Mono.just(updated));

        StepVerifier.create(productUseCase.updateProductName(1L, "Gaming Laptop"))
                .expectNextMatches(p -> p.getName().equals("Gaming Laptop"))
                .verifyComplete();
    }
}

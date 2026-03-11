package com.accenture.franchise.application.usecase;

import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.repository.BranchRepository;
import com.accenture.franchise.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductUseCase {

    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public Mono<Product> addProductToBranch(Long branchId, String name, Integer stock) {
        log.info("Adding product '{}' to branch: {}", name, branchId);
        return branchRepository.existsById(branchId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Branch not found with id: " + branchId));
                    }
                    Product product = Product.builder()
                            .name(name)
                            .stock(stock)
                            .branchId(branchId)
                            .build();
                    return productRepository.save(product);
                });
    }

    public Mono<Void> deleteProduct(Long productId) {
        log.info("Deleting product: {}", productId);
        return productRepository.existsById(productId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Product not found with id: " + productId));
                    }
                    return productRepository.deleteById(productId);
                });
    }

    public Mono<Product> updateStock(Long productId, Integer newStock) {
        log.info("Updating stock of product {} to: {}", productId, newStock);
        return productRepository.existsById(productId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Product not found with id: " + productId));
                    }
                    return productRepository.updateStock(productId, newStock);
                });
    }

    public Mono<Product> updateProductName(Long productId, String newName) {
        log.info("Updating product {} name to: {}", productId, newName);
        return productRepository.existsById(productId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Product not found with id: " + productId));
                    }
                    return productRepository.updateName(productId, newName);
                });
    }
}

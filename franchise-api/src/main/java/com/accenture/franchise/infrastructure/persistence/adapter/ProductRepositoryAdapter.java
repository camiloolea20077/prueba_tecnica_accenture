package com.accenture.franchise.infrastructure.persistence.adapter;

import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.repository.ProductRepository;
import com.accenture.franchise.infrastructure.persistence.mapper.ProductMapper;
import com.accenture.franchise.infrastructure.persistence.repository.ProductR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductR2dbcRepository r2dbcRepository;


    @Override
    public Mono<Product> save(Product product) {
        return r2dbcRepository.save(ProductMapper.toEntity(product))
                .map(ProductMapper::toDomain);
    }

    @Override
    public Mono<Product> findById(Long id) {
        return r2dbcRepository.findById(id)
                .map(ProductMapper::toDomain);
    }

    @Override
    public Flux<Product> findByBranchId(Long branchId) {
        return r2dbcRepository.findByBranchId(branchId)
                .map(ProductMapper::toDomain);
    }

    @Override
    public Mono<Product> findTopStockByBranchId(Long branchId) {
        return r2dbcRepository.findTopByBranchIdOrderByStockDesc(branchId)
                .map(ProductMapper::toDomain);
    }

    @Override
    public Mono<Product> updateStock(Long id, Integer newStock) {
        return r2dbcRepository.updateStockById(id, newStock)
                .then(r2dbcRepository.findById(id))
                .map(ProductMapper::toDomain);
    }

    @Override
    public Mono<Product> updateName(Long id, String newName) {
        return r2dbcRepository.updateNameById(id, newName)
                .then(r2dbcRepository.findById(id))
                .map(ProductMapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return r2dbcRepository.deleteById(id);
    }

    @Override
    public Mono<Boolean> existsById(Long id) {
        return r2dbcRepository.existsById(id);
    }
}

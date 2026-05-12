package com.example.tradecms.repo;

import com.example.tradecms.domain.Common.ProductStatus;
import com.example.tradecms.domain.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByStatusAndNameContainingIgnoreCase(ProductStatus status, String name, Pageable pageable);
    Page<Product> findByStatusAndCategory_IdAndNameContainingIgnoreCase(ProductStatus status, Long categoryId, String name, Pageable pageable);
    List<Product> findTop8ByStatusAndRecommendedTrueOrderBySortOrderAscUpdatedAtDesc(ProductStatus status);
    Optional<Product> findBySlug(String slug);
    long countByStatus(ProductStatus status);
}

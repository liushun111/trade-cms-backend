package com.example.tradecms.repo;

import com.example.tradecms.domain.ProductCategory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {
    List<ProductCategory> findByEnabledTrueOrderBySortOrderAscUpdatedAtDesc();
    Optional<ProductCategory> findBySlug(String slug);
}

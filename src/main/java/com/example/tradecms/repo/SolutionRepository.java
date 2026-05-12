package com.example.tradecms.repo;

import com.example.tradecms.domain.Common.PublishStatus;
import com.example.tradecms.domain.Solution;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolutionRepository extends JpaRepository<Solution, Long> {
    Page<Solution> findByStatusOrderBySortOrderAscUpdatedAtDesc(PublishStatus status, Pageable pageable);
    Optional<Solution> findBySlug(String slug);
}

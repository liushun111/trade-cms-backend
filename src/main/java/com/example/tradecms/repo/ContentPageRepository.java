package com.example.tradecms.repo;

import com.example.tradecms.domain.Common.PageType;
import com.example.tradecms.domain.ContentPage;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentPageRepository extends JpaRepository<ContentPage, Long> {
    Optional<ContentPage> findByType(PageType type);
}

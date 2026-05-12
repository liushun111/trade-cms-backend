package com.example.tradecms.repo;

import com.example.tradecms.domain.Common.InquiryStatus;
import com.example.tradecms.domain.Inquiry;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
    Page<Inquiry> findByStatusAndEmailContainingIgnoreCase(InquiryStatus status, String email, Pageable pageable);
    Page<Inquiry> findByEmailContainingIgnoreCase(String email, Pageable pageable);
    Page<Inquiry> findByCreatedAtBetween(Instant start, Instant end, Pageable pageable);
    long countByStatus(InquiryStatus status);
    List<Inquiry> findTop8ByOrderByCreatedAtDesc();
}

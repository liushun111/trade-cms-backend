package com.example.tradecms.controller;

import com.example.tradecms.domain.Common.InquiryStatus;
import com.example.tradecms.domain.Inquiry;
import com.example.tradecms.repo.InquiryRepository;
import com.example.tradecms.service.AuditService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/inquiries")
public class AdminInquiryController {
    private final InquiryRepository inquiries;
    private final AuditService audit;

    public AdminInquiryController(InquiryRepository inquiries, AuditService audit) {
        this.inquiries = inquiries;
        this.audit = audit;
    }

    @GetMapping
    public Object list(@RequestParam(required = false) InquiryStatus status,
                       @RequestParam(defaultValue = "") String email,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        if (status != null) return inquiries.findByStatusAndEmailContainingIgnoreCase(status, email, pageable);
        return inquiries.findByEmailContainingIgnoreCase(email, pageable);
    }

    @GetMapping("/{id}")
    public Inquiry detail(@PathVariable Long id) {
        return inquiries.findById(id).orElseThrow();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("!hasRole('READONLY')")
    public Inquiry updateStatusAndNote(@PathVariable Long id, @RequestBody Inquiry patch) {
        Inquiry inquiry = inquiries.findById(id).orElseThrow();
        if (patch.status != null) inquiry.status = patch.status;
        if (patch.followNote != null) inquiry.followNote = patch.followNote;
        audit.record("FOLLOW", "Inquiry", id);
        return inquiries.save(inquiry);
    }
}

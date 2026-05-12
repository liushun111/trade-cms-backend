package com.example.tradecms.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "audit_logs")
public class AuditLog extends BaseEntity {
    public String username;
    public String action;
    public String resourceType;
    public Long resourceId;
    public String ip;
}

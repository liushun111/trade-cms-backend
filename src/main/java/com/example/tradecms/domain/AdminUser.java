package com.example.tradecms.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "admin_users")
public class AdminUser extends BaseEntity {
    public String username;
    public String passwordHash;
    public String realName;
    public String email;
    public String phone;
    public boolean enabled = true;
    public Instant lastLoginAt;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "admin_user_roles")
    public Set<Role> roles = new LinkedHashSet<>();
}

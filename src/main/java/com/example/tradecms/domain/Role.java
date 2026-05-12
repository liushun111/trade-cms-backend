package com.example.tradecms.domain;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "roles")
public class Role extends BaseEntity {
    public String code;
    public String name;
    public String description;
    @ElementCollection(fetch = FetchType.EAGER)
    public Set<String> permissions = new LinkedHashSet<>();
}

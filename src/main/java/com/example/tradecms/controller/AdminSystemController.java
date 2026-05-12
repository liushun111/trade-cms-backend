package com.example.tradecms.controller;

import com.example.tradecms.domain.AdminUser;
import com.example.tradecms.domain.Role;
import com.example.tradecms.domain.SiteConfig;
import com.example.tradecms.repo.AdminUserRepository;
import com.example.tradecms.repo.RoleRepository;
import com.example.tradecms.repo.SiteConfigRepository;
import com.example.tradecms.service.AuditService;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/system")
public class AdminSystemController {
    private final SiteConfigRepository siteConfigs;
    private final AdminUserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final AuditService audit;

    public AdminSystemController(SiteConfigRepository siteConfigs, AdminUserRepository users, RoleRepository roles,
                                 PasswordEncoder passwordEncoder, AuditService audit) {
        this.siteConfigs = siteConfigs;
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.audit = audit;
    }

    @GetMapping("/config")
    public SiteConfig config() {
        return siteConfigs.findAll().stream().findFirst().orElseGet(() -> siteConfigs.save(new SiteConfig()));
    }

    @PutMapping("/config")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public SiteConfig updateConfig(@RequestBody SiteConfig config) {
        config.id = siteConfigs.findAll().stream().findFirst().map(c -> c.id).orElse(config.id);
        SiteConfig saved = siteConfigs.save(config);
        audit.record("UPDATE", "SiteConfig", saved.id);
        return saved;
    }

    @GetMapping("/roles")
    public Object roles() {
        return roles.findAll();
    }

    @PostMapping("/roles")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Role createRole(@RequestBody Role role) {
        Role saved = roles.save(role);
        audit.record("CREATE", "Role", saved.id);
        return saved;
    }

    @PutMapping("/roles/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Role updateRole(@PathVariable Long id, @RequestBody Role role) {
        role.id = id;
        audit.record("UPDATE", "Role", id);
        return roles.save(role);
    }

    @DeleteMapping("/roles/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Map<String, Boolean> deleteRole(@PathVariable Long id) {
        roles.deleteById(id);
        audit.record("DELETE", "Role", id);
        return Map.of("deleted", true);
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Object users() {
        return users.findAll();
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AdminUser createUser(@RequestBody UserRequest request) {
        AdminUser user = new AdminUser();
        apply(user, request);
        user.passwordHash = passwordEncoder.encode(request.password() == null ? "123456" : request.password());
        AdminUser saved = users.save(user);
        audit.record("CREATE", "AdminUser", saved.id);
        return saved;
    }

    @PutMapping("/users/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AdminUser updateUser(@PathVariable Long id, @RequestBody UserRequest request) {
        AdminUser user = users.findById(id).orElseThrow();
        apply(user, request);
        AdminUser saved = users.save(user);
        audit.record("UPDATE", "AdminUser", id);
        return saved;
    }

    @PatchMapping("/users/{id}/password")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Map<String, Boolean> resetPassword(@PathVariable Long id, @RequestBody PasswordRequest request) {
        AdminUser user = users.findById(id).orElseThrow();
        user.passwordHash = passwordEncoder.encode(request.password());
        users.save(user);
        audit.record("RESET_PASSWORD", "AdminUser", id);
        return Map.of("updated", true);
    }

    private void apply(AdminUser user, UserRequest request) {
        user.username = request.username();
        user.realName = request.realName();
        user.email = request.email();
        user.phone = request.phone();
        user.enabled = request.enabled();
        Set<Role> selected = new LinkedHashSet<>();
        Set<Long> roleIds = request.roleIds() == null ? Set.of() : request.roleIds();
        for (Long roleId : roleIds) selected.add(roles.findById(roleId).orElseThrow());
        user.roles = selected;
    }

    public record UserRequest(String username, String password, String realName, String email, String phone,
                              boolean enabled, Set<Long> roleIds) {}
    public record PasswordRequest(String password) {}
}

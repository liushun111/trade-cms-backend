package com.example.tradecms.auth;

import com.example.tradecms.domain.AdminUser;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class AdminPrincipal implements UserDetails {
    public final AdminUser user;

    public AdminPrincipal(AdminUser user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> roles = user.roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.code))
                .toList();
        return roles;
    }

    @Override public String getPassword() { return user.passwordHash; }
    @Override public String getUsername() { return user.username; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return user.enabled; }
}

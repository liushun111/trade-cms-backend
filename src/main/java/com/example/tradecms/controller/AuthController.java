package com.example.tradecms.controller;

import com.example.tradecms.auth.AdminPrincipal;
import com.example.tradecms.auth.JwtService;
import com.example.tradecms.domain.AdminUser;
import com.example.tradecms.repo.AdminUserRepository;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.Map;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final AdminUserRepository users;

    public AuthController(AuthenticationManager authManager, JwtService jwtService, AdminUserRepository users) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.users = users;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest request) {
        var auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        AdminUser user = ((AdminPrincipal) auth.getPrincipal()).user;
        user.lastLoginAt = Instant.now();
        users.save(user);
        return Map.of("token", jwtService.create(user), "user", user);
    }

    @GetMapping("/logout")
    public Map<String, String> logout() {
        return Map.of("message", "Client should discard the bearer token.");
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
}

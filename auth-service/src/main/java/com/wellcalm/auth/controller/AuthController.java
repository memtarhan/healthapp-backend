package com.wellcalm.auth.controller;

import com.wellcalm.auth.service.AuthService;
import com.wellcalm.common.dto.*;
import com.wellcalm.common.entity.User;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registration request for email: {}", request.getEmail());
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        log.info("Login request for email: {}", request.getEmail());
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = getEmailFromAuthentication(authentication);
        log.info("Get current user request for email: {}", email);
        return ResponseEntity.ok(authService.getCurrentUserResponse(email));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        log.info("Token refresh request");
        return ResponseEntity.ok(authService.refreshToken(refreshToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = getEmailFromAuthentication(authentication);
        log.info("Logout request for email: {}", email);
        authService.logout(email);
        return ResponseEntity.ok(Map.of("success", true, "message", "Logged out successfully"));
    }

    @GetMapping("/verify-email")
    public ResponseEntity<Map<String, Object>> verifyEmail(@RequestParam("token") String token) {
        log.info("Email verification request with token");
        authService.verifyEmail(token);
        return ResponseEntity.ok(Map.of("success", true, "message", "Email adresiniz başarıyla doğrulandı. Şimdi giriş yapabilirsiniz."));
    }

    @PostMapping("/expert-apply")
    public ResponseEntity<ExpertApplicationDTO> expertApply(@Valid @RequestBody ExpertApplyRequest request) {
        log.info("Expert application request: {} - {}", request.getEmail(), request.getRole());
        return ResponseEntity.ok(authService.expertApply(request));
    }

    @PostMapping("/create-admin")
    public ResponseEntity<User> createAdmin(@Valid @RequestBody CreateAdminRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = getEmailFromAuthentication(authentication);
        User currentUser = authService.getCurrentUser(email);

        log.info("Create admin request by SUPER_ADMIN: {}", email);
        return ResponseEntity.ok(authService.createAdminAccount(request, currentUser));
    }

    private String getEmailFromAuthentication(Authentication authentication) {
        if (authentication != null && authentication
                .getPrincipal() instanceof com.wellcalm.common.security.JwtAuthenticationFilter.UserDetailsImpl) {
            return ((com.wellcalm.common.security.JwtAuthenticationFilter.UserDetailsImpl) authentication
                    .getPrincipal()).getEmail();
        }
        return authentication != null ? authentication.getName() : "anonymous";
    }
}

package com.wellcalm.common.security;

import com.wellcalm.common.entity.UserRole;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    public JwtAuthenticationFilter(@Lazy JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        try {
            String token = getJwtFromRequest(request);

            if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)) {
                String email = jwtTokenProvider.getEmailFromToken(token);
                UserRole role = jwtTokenProvider.getRoleFromToken(token);
                Long userId = jwtTokenProvider.getIdFromToken(token);

                if (email != null && role != null) {
                    List<GrantedAuthority> authorities = new java.util.ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.name()));

                    if (role.isExpertRole()) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_EXPERT"));
                    }

                    // Create minimal user details equivalent or custom principal
                    UserDetailsImpl principal = new UserDetailsImpl(userId, email, role, authorities);

                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            principal, null, authorities);

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception ex) {
            logger.error("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    // Simple Principal class to hold user info extracted from token
    public static class UserDetailsImpl {
        private Long id;
        private String email;
        private UserRole role;
        private List<GrantedAuthority> authorities;

        public UserDetailsImpl(Long id, String email, UserRole role, List<GrantedAuthority> authorities) {
            this.id = id;
            this.email = email;
            this.role = role;
            this.authorities = authorities;
        }

        public Long getId() {
            return id;
        }

        public String getEmail() {
            return email;
        }

        public UserRole getRole() {
            return role;
        }

        public List<GrantedAuthority> getAuthorities() {
            return authorities;
        }

        // Add toString for logging
        @Override
        public String toString() {
            return "User[id=" + id + ", email=" + email + ", role=" + role + "]";
        }
    }
}

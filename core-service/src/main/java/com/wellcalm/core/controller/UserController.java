package com.wellcalm.core.controller;

import com.wellcalm.common.dto.UserSessionCreditDTO;
import com.wellcalm.core.service.UserCreditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for user-related endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserCreditService userCreditService;

    /**
     * Get current user's session credits
     */
    @GetMapping("/credits")
    public ResponseEntity<UserSessionCreditDTO> getUserCredits() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        com.wellcalm.common.security.JwtAuthenticationFilter.UserDetailsImpl principal =
                (com.wellcalm.common.security.JwtAuthenticationFilter.UserDetailsImpl) authentication.getPrincipal();
        String email = principal.getEmail();
        log.info("Get credits request for user: {}", email);
        return ResponseEntity.ok(userCreditService.getUserCredits(email));
    }
}

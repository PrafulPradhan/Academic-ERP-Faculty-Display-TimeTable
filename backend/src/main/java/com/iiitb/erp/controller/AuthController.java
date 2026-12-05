package com.iiitb.erp.controller;

import com.iiitb.erp.dto.AuthStatusResponse;
import com.iiitb.erp.dto.UserProfileResponse;
import com.iiitb.erp.security.AuthenticatedUser;
import com.iiitb.erp.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes OAuth configuration readiness and authenticated user profile endpoints.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/status")
    public ResponseEntity<AuthStatusResponse> getAuthStatus() {
        return ResponseEntity.ok(authService.getAuthStatus());
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMe(@AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(authService.getCurrentUserProfile(principal));
    }
}

package com.iiitb.erp.security;

import com.iiitb.erp.entity.UserAccount;
import com.iiitb.erp.repository.UserAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Optional;

/**
 * Handles post-Google OAuth login: verifies authorized email, account active status,
 * role mapping, issues a stateless JWT, and redirects cleanly to the React frontend.
 */
@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserAccountRepository userAccountRepository;
    private final JwtService jwtService;
    private final String frontendUrl;

    public OAuth2LoginSuccessHandler(
            UserAccountRepository userAccountRepository,
            JwtService jwtService,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl) {
        this.userAccountRepository = userAccountRepository;
        this.jwtService = jwtService;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        Boolean emailVerified = oauthUser.getAttribute("email_verified");

        invalidateSession(request);

        if (email == null || email.isBlank()) {
            redirectWithError(response, "EMAIL_MISSING", "");
            return;
        }
        if (Boolean.FALSE.equals(emailVerified)) {
            redirectWithError(response, "EMAIL_NOT_VERIFIED", email);
            return;
        }

        Optional<UserAccount> accountOpt = userAccountRepository.findByEmailIgnoreCaseWithEmployee(email.trim());
        if (accountOpt.isEmpty()) {
            redirectWithError(response, "UNREGISTERED_EMAIL", email);
            return;
        }

        UserAccount user = accountOpt.get();
        if (!user.isActive()) {
            redirectWithError(response, "ACCOUNT_DISABLED", email);
            return;
        }

        if (user.getRole() == Role.FACULTY && user.getEmployee() == null) {
            redirectWithError(response, "FACULTY_PROFILE_MISSING", email);
            return;
        }

        user.setLastLoginAt(Instant.now());
        userAccountRepository.save(user);

        String jwt = jwtService.generateToken(user);
        String targetUrl = frontendUrl + "/oauth/callback#token=" + URLEncoder.encode(jwt, StandardCharsets.UTF_8);
        response.sendRedirect(targetUrl);
    }

    private void invalidateSession(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    private void redirectWithError(HttpServletResponse response, String errorCode, String email) throws IOException {
        String url = UriComponentsBuilder.fromUriString(frontendUrl + "/login")
                .queryParam("error", errorCode)
                .queryParam("email", email)
                .build()
                .toUriString();
        response.sendRedirect(url);
    }
}

package com.iiitb.erp.service;

import com.iiitb.erp.dto.AuthStatusResponse;
import com.iiitb.erp.dto.UserProfileResponse;
import com.iiitb.erp.entity.UserAccount;
import com.iiitb.erp.exception.ResourceNotFoundException;
import com.iiitb.erp.mapper.TimetableMapper;
import com.iiitb.erp.repository.UserAccountRepository;
import com.iiitb.erp.security.AuthenticatedUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provides authentication configuration status and current user profile retrieval.
 */
@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final TimetableMapper mapper;
    private final String googleClientId;
    private final String googleClientSecret;

    public AuthService(
            UserAccountRepository userAccountRepository,
            TimetableMapper mapper,
            @Value("${spring.security.oauth2.client.registration.google.client-id:}") String googleClientId,
            @Value("${spring.security.oauth2.client.registration.google.client-secret:}") String googleClientSecret) {
        this.userAccountRepository = userAccountRepository;
        this.mapper = mapper;
        this.googleClientId = googleClientId;
        this.googleClientSecret = googleClientSecret;
    }

    public AuthStatusResponse getAuthStatus() {
        boolean configured = isRealCredential(googleClientId) && isRealCredential(googleClientSecret);
        return new AuthStatusResponse(configured, "/oauth2/authorization/google");
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(AuthenticatedUser principal) {
        UserAccount user = userAccountRepository.findByEmailIgnoreCaseWithEmployee(principal.email())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "USER_NOT_FOUND", "Authenticated user record was not found."));
        return mapper.toUserProfile(user);
    }

    private boolean isRealCredential(String value) {
        return value != null && !value.isBlank() && !value.startsWith("placeholder-");
    }
}

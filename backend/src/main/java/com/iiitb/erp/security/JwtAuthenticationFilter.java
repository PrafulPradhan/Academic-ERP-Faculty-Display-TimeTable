package com.iiitb.erp.security;

import com.iiitb.erp.entity.UserAccount;
import com.iiitb.erp.repository.UserAccountRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Extracts and verifies Bearer JWT tokens on incoming API requests and binds RBAC authorities.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserAccountRepository userAccountRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserAccountRepository userAccountRepository) {
        this.jwtService = jwtService;
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7).trim();
        if (token.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String email = jwtService.extractEmail(token);
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                Optional<UserAccount> userOpt = userAccountRepository.findByEmailIgnoreCaseWithEmployee(email);
                if (userOpt.isPresent()) {
                    UserAccount user = userOpt.get();
                    if (user.isActive()) {
                        Integer empId = user.getEmployee() != null ? user.getEmployee().getEmployeeId() : null;
                        AuthenticatedUser principal = new AuthenticatedUser(
                                user.getUserId(),
                                user.getEmail(),
                                user.getFullName(),
                                user.getRole(),
                                empId
                        );
                        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
                        var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            }
        } catch (JwtException | IllegalArgumentException ignored) {
            // Leave SecurityContext unauthenticated; RestAuthenticationEntryPoint returns clean 401 JSON.
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}

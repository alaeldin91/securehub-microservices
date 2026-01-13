package com.alaeldin.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;


@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;

    /**
     * @param jwtTokenProvider JWT token provider for validation
     * @param jwtProperties JWT configuration properties
     */

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, JwtProperties jwtProperties) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.jwtProperties = jwtProperties;
    }

    /**
     * Filters each request to validate JWT token and set authentication
     *
     * @param request     HTTP request
     * @param response    HTTP response
     * @param filterChain filter chain
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader(jwtProperties.getHeaderName());

        // Check if Authorization header is present and has Bearer prefix
        if (authHeader == null || !jwtProperties.hasValidPrefix(authHeader)) {
            log.debug("No valid JWT token found in request headers for URI: {}", request.getRequestURI());
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Extract JWT token by removing the Bearer prefix
            final String jwt = authHeader.substring(jwtProperties.getTokenPrefixLength());

            // Validate the token
            if (jwtTokenProvider.validateToken(jwt)) {
                // Extract username and role from token
                String username = jwtTokenProvider.extractUsername(jwt);
                String role = jwtTokenProvider.extractRole(jwt);

                log.debug("JWT token validated for user: {} with role: {}", username, role);

                // Check if user is not already authenticated
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Create authorities list from role
                    List<SimpleGrantedAuthority> authorities = role != null
                            ? Collections.singletonList(new SimpleGrantedAuthority(role))
                            : Collections.emptyList();

                    // Create authentication token
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            authorities
                    );

                    // Set authentication details
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Set authentication in SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    log.debug("Authentication set in SecurityContext for user: {}", username);
                }
            } else {
                log.warn("Invalid JWT token in request to URI: {}", request.getRequestURI());
            }

        } catch (Exception e) {
            log.error("Error processing JWT token: {}", e.getMessage());
            // Don't throw exception, just continue without authentication
            // This allows the request to proceed and be handled by Spring Security's
            // authorization rules (will result in 401/403 if authentication is required)
        }

        // Continue with the filter chain
        filterChain.doFilter(request, response);
    }

    /**
     * @param request HTTP request
     * @return false to skip filtering, true to apply filter
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // By default, filter all requests
        // Services can override this to exclude public endpoints
        return false;
    }
}


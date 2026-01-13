package com.alaeldin.securehub_auth_service.security;

import com.alaeldin.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtTokenGenerator {

    private static final String ROLE_CLAIM = "role";
    private static final String USER_ID_CLAIM = "userId";

    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Generates a JWT token for the given user details
     *
     * @param userDetails user details from authentication
     * @return generated JWT token
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();

        // Extract and add role to claims
        String role = extractUserRole(userDetails);
        claims.put(ROLE_CLAIM, role);

        log.debug("Generating JWT token for user: {} with role: {}",
                  userDetails.getUsername(), role);

        // Use the shared JwtTokenProvider to create the token
        return jwtTokenProvider.createToken(userDetails.getUsername(), claims);
    }

    /**
     * Generates a JWT token
     *
     * @param userDetails user details from authentication
     * @param additionalClaims additional claims
     * @return generated JWT token
     */
    public String generateToken(UserDetails userDetails, Map<String, Object> additionalClaims) {
        Map<String, Object> claims = new HashMap<>(additionalClaims);

        // Extract and add role to claims
        String role = extractUserRole(userDetails);
        claims.put(ROLE_CLAIM, role);

        log.debug("Generating JWT token for user: {} with role: {} and additional claims",
                  userDetails.getUsername(), role);

        // Use the shared JwtTokenProvider to create the token
        return jwtTokenProvider.createToken(userDetails.getUsername(), claims);
    }

    /**
     * @param userDetails user details
     * @return user's role (first authority) or "USER" as default
     */
    private String extractUserRole(UserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("ROLE_USER");
    }
}


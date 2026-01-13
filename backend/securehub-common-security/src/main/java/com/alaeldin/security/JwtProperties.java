package com.alaeldin.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT Configuration Properties
 * Reads JWT settings from application.yml under 'app.jwt' prefix
 *
 * @author SecureHub Team
 * @version 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    /**
     * Secret key for JWT signing and verification
     * Must be base64 encoded and at least 256 bits (32 bytes)
     */
    private String secret;

    /**
     * JWT token expiration time in milliseconds
     * Default: 36000000 (10 hours)
     */
    private long expirationMs = 36000000L;

    /**
     * HTTP header name for JWT token
     * Default: Authorization
     */
    private String headerName = "Authorization";

    /**
     * Token prefix in the Authorization header
     * Default: "Bearer "
     */
    private String tokenPrefix = "Bearer ";

    /**
     * Get the length of the token prefix for substring operations
     *
     * @return length of token prefix
     */
    public int getTokenPrefixLength() {
        return tokenPrefix != null ? tokenPrefix.length() : 0;
    }

    /**
     * Check if the authorization header starts with the Bearer prefix
     *
     * @param authHeader the authorization header value
     * @return true if header starts with Bearer prefix
     */
    public boolean hasValidPrefix(String authHeader) {
        return authHeader != null && authHeader.startsWith(tokenPrefix);
    }
}


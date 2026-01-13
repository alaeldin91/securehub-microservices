package com.alaeldin.securehub_auth_service.service;

import com.alaeldin.securehub_auth_service.dto.request.LoginRequest;
import com.alaeldin.securehub_auth_service.dto.resposne.LoginResponse;

/**
 * Service interface for user authentication operations.
 */
public interface LoginService {
    /**
     * Authenticates a user with provided credentials.
     *
     * @param loginRequest the login credentials
     * @return LoginResponse containing user details and JWT token
     */
    LoginResponse login(LoginRequest loginRequest);
}

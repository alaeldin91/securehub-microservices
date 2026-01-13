package com.alaeldin.securehub_auth_service.service;

import com.alaeldin.securehub_auth_service.dto.request.UserRequest;
import com.alaeldin.securehub_auth_service.dto.resposne.UserResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface UserService {

    /**
     * Create a new user.
     *
     * @param userRequest the user creation request containing necessary details
     * @return the UUID of the newly created user
     */

    String createUser(UserRequest userRequest);

    /**
     * Find a user by their unique identifier.
     *
     * @param userId the UUID of the user
     * @return the user response DTO
     */
    UserResponse findByUserId(UUID userId);


    /**
     * Update an existing user.
     *
     * @param userId the UUID of the user to update
     * @param userRequest the update request containing new values
     * @return the updated user response DTO
     */
    UserResponse updateUser(UUID userId, UserRequest userRequest);

    /**
     * Delete a user by their unique identifier.
     *
     * @param userId the UUID of the user to delete
     */
    void deleteUser(UUID userId);


    /**
     * Check if a user exists by email.
     *
     * @param email the email to check
     * @return true if a user with the email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Get all users with pagination.
     *
     * @param size the pagination information
     * @return a page of user response DTOs
     */
    Page<UserResponse> getAllUsers(int size, int page);
}

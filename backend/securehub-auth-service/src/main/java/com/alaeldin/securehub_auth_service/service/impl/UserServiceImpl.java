package com.alaeldin.securehub_auth_service.service.impl;

import com.alaeldin.securehub_auth_service.constant.Role;
import com.alaeldin.securehub_auth_service.constant.Status;
import com.alaeldin.securehub_auth_service.domain.User;
import com.alaeldin.securehub_auth_service.dto.request.LoginRequest;
import com.alaeldin.securehub_auth_service.dto.request.UserRequest;
import com.alaeldin.securehub_auth_service.dto.resposne.LoginResponse;
import com.alaeldin.securehub_auth_service.dto.resposne.UserResponse;
import com.alaeldin.securehub_auth_service.exception.EmailAlreadyExistsException;
import com.alaeldin.securehub_auth_service.exception.ResourceNotFoundException;
import com.alaeldin.securehub_auth_service.mapper.UserMapper;
import com.alaeldin.securehub_auth_service.repository.UserJpaRepository;
import com.alaeldin.securehub_auth_service.security.JwtTokenGenerator;
import com.alaeldin.securehub_auth_service.service.EmailValidationService;
import com.alaeldin.securehub_auth_service.service.LoginService;
import com.alaeldin.securehub_auth_service.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
public class UserServiceImpl implements LoginService, UserService {

    private final UserJpaRepository userJpaRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenGenerator jwtTokenGenerator;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final EmailValidationService emailValidationService;

    /**
     * Authenticates a user and generates a JWT token.
     *
     * @param loginRequest the login credentials
     * @return LoginResponse containing user details and JWT token
     * @throws BadCredentialsException if authentication fails
     * @throws ResourceNotFoundException if user is not found after authentication
     */
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        String email = loginRequest.getEmail();
        log.info("Login attempt for email: {}", email);

        try {
            // Authenticate user credentials
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, loginRequest.getPassword())
            );

            // Retrieve user details from the database
            User user = userJpaRepository.findByEmail(email);
            if (user == null) {
                log.error("User not found with email: {} after successful authentication", email);
                throw new ResourceNotFoundException("User", "email", email);
            }

            // Generate JWT token
            String token = jwtTokenGenerator.generateToken(user);
            log.info("Successfully generated JWT token for email: {}", email);

            // Build and return login response
            return LoginResponse.builder()
                    .id(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .role(user.getRole().getdbValue())
                    .status(user.getStatus())
                    .token(token)
                    .createdDate(user.getCreatedDate())
                    .build();

        } catch (BadCredentialsException ex) {
            log.error("Authentication failed for email: {}", email);
            throw new BadCredentialsException("Invalid email or password");
        }
    }

    /**
     * Creates a new user .
     *
     * @param userRequest the user creation request
     * @return the UUID  of the newly created user
     * @throws IllegalArgumentException if userRequest is null or required fields are missing
     * @throws EmailAlreadyExistsException if email is already registered
     */
    @Override
    @Transactional
    public String createUser(UserRequest userRequest) {
        log.info("Attempting to create new user");

        // Validate input
        if (userRequest == null) {
            log.error("UserRequest cannot be null");
            throw new IllegalArgumentException("UserRequest cannot be null");
        }

        if (userRequest.getEmail() == null || userRequest.getEmail().isBlank()) {
            log.error("Email cannot be null or blank");
            throw new IllegalArgumentException("Email is required");
        }

        if (userRequest.getPassword() == null || userRequest.getPassword().isBlank()) {
            log.error("Password cannot be null or blank");
            throw new IllegalArgumentException("Password is required");
        }

        if (userRequest.getName() == null || userRequest.getName().isBlank()) {
            log.error("Name cannot be null or blank");
            throw new IllegalArgumentException("Name is required");
        }

        // Normalize and check email existence
        String normalizedEmail = userRequest.getEmail().trim().toLowerCase();
        log.debug("Checking if email already exists: {}", normalizedEmail);

        if (existsByEmail(normalizedEmail)) {
            log.warn("Attempt to create user with existing email: {}", normalizedEmail);
            throw new EmailAlreadyExistsException("Email already exists", normalizedEmail);
        }

        // Validate email with external service
        log.info("Validating email with external service: {}", normalizedEmail);
        try {
            Boolean isEmailValid = emailValidationService.isEmailTypeValid(normalizedEmail).get();
            if (!isEmailValid) {
                log.warn("Email validation failed for: {}", normalizedEmail);
                throw new IllegalArgumentException("Email validation failed. Email type is not supported.");
            }

            String emailType = emailValidationService.getEmailType(normalizedEmail).get();
            log.info("Email validation successful for: {} with type: {}", normalizedEmail, emailType);

        } catch (Exception e) {
            log.error("Error during email validation for: {}", normalizedEmail, e);
            // You can choose to fail hard or continue based on business requirements
            // For now, we'll log the error but continue with user creation
            log.warn("Proceeding with user creation despite email validation error");
        }

        try {
            // Convert DTO to Entity
            User user = userMapper.toUserEntity(userRequest);

            // Set normalized email
            user.setEmail(normalizedEmail);

            // Encrypt password
            String encryptedPassword = passwordEncoder.encode(userRequest.getPassword());
            user.setPassword(encryptedPassword);
            log.debug("Password encrypted successfully");

            // Set default values if not provided
            if (user.getStatus() == null) {
                user.setStatus(Status.ACTIVE);
                log.debug("Setting default status: ACTIVE");
            }

            if (userRequest.getRole() == null || userRequest.getRole().isBlank()) {
                user.setRole(Role.USER);
                log.debug("Setting default role: USER");
            }

            // Save user
            User savedUser = userJpaRepository.save(user);
            log.info("User successfully created with ID: {} and email: {}", savedUser.getId(), savedUser.getEmail());

            return savedUser.getId().toString();

        } catch (EmailAlreadyExistsException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Error creating user with email: {}", normalizedEmail, ex);
            throw new RuntimeException("Failed to create user: " + ex.getMessage(), ex);
        }
    }

    @Override
    public UserResponse findByUserId(UUID userId) {

        User user = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId.toString()));
       log.info("User found with ID: {}", userId);

        return userMapper.toUserResponse(user);
    }

    /**
     * Updates an existing user's information.
     *
     * @param userId the UUID of the user to update
     * @param userRequest the updated user information
     * @return UserResponse containing the updated user details
     * @throws ResourceNotFoundException if user is not found
     * @throws IllegalArgumentException if userRequest is null or invalid
     * @throws EmailAlreadyExistsException if email is being changed to an already existing email
     */
    @Override
    @Transactional
    public UserResponse updateUser(UUID userId, UserRequest userRequest) {
        log.info("Attempting to update user with ID: {}", userId);

        // Validate input
        if (userRequest == null) {
            log.error("UserRequest cannot be null");
            throw new IllegalArgumentException("UserRequest cannot be null");
        }

        // Retrieve existing user
        User user = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId.toString()));

        String originalEmail = user.getEmail();
        log.debug("Found user with email: {}", originalEmail);

        // Update name if provided
        if (userRequest.getName() != null && !userRequest.getName().isBlank()) {
            user.setName(userRequest.getName().trim());
            log.debug("Updating name to: {}", userRequest.getName());
        }

        // Update email if provided and different
        if (userRequest.getEmail() != null && !userRequest.getEmail().isBlank()) {
            String normalizedEmail = userRequest.getEmail().trim().toLowerCase();

            // Check if email is being changed
            if (!normalizedEmail.equals(originalEmail)) {
                log.debug("Email change detected from {} to {}", originalEmail, normalizedEmail);

                // Check if new email already exists
                if (existsByEmail(normalizedEmail)) {
                    log.warn("Attempt to update user with existing email: {}", normalizedEmail);
                    throw new EmailAlreadyExistsException("Email already exists", normalizedEmail);
                }

                user.setEmail(normalizedEmail);
                log.debug("Email updated successfully");
            }
        }

        // Update role if provided
        if (userRequest.getRole() != null && !userRequest.getRole().isBlank()) {
            try {
                Role role = Role.fromDbValue(userRequest.getRole());
                user.setRole(role);
                log.debug("Updating role to: {}", role);
            } catch (IllegalArgumentException ex) {
                log.error("Invalid role value: {}", userRequest.getRole());
                throw new IllegalArgumentException("Invalid role: " + userRequest.getRole());
            }
        }

        // Update status if provided
        if (userRequest.getStatus() != null) {
            user.setStatus(userRequest.getStatus());
            log.debug("Updating status to: {}", userRequest.getStatus());
        }

        if (userRequest.getPassword() != null && !userRequest.getPassword().isBlank()) {
            log.debug("Password update requested, encrypting new password");
            String encryptedPassword = passwordEncoder.encode(userRequest.getPassword());
            user.setPassword(encryptedPassword);
        }

        // Save updated user
        User updatedUser = userJpaRepository.save(user);
        log.info("User successfully updated with ID: {}", userId);

        return userMapper.toUserResponse(updatedUser);
    }

    /**
     * @param userId the UUID of the user to delete
     * @throws IllegalArgumentException if userId is null
     * @throws ResourceNotFoundException if user is not found
     */
    @Override
    @Transactional
    public void deleteUser(UUID userId) {
        log.info("Attempting to delete user with ID: {}", userId);

        // Validate input
        if (userId == null) {
            log.error("User ID cannot be null");
            throw new IllegalArgumentException("User ID cannot be null");
        }

        // Retrieve user to ensure it exists and get details for logging
        User user = userJpaRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User", "id", userId.toString());
                });

        String userEmail = user.getEmail();
        String userName = user.getName();
        log.debug("Found user to delete - Email: {}, Name: {}", userEmail, userName);

        try {
            // Perform deletion
            userJpaRepository.delete(user);
            log.info("User successfully deleted - ID: {}, Email: {}, Name: {}", userId, userEmail, userName);
        } catch (Exception ex) {
            log.error("Failed to delete user with ID: {} due to: {}", userId, ex.getMessage(), ex);
            throw new RuntimeException("Failed to delete user: " + ex.getMessage(), ex);
        }
    }


    /**
     * Checks if a user exists with the given email address.
     *
     * @param email the email address to check
     * @return true if a user with the email exists, false otherwise
     * @throws IllegalArgumentException if email is null or blank
     */
    @Override
    public boolean existsByEmail(String email) {
        log.debug("Checking if user exists with email: {}", email);

        // Validate input
        if (email == null || email.isBlank()) {
            log.warn("Email validation failed: email is null or blank");
            throw new IllegalArgumentException("Email must not be null or blank");
        }

        // Normalize email (trim whitespace and convert to lowercase)
        String normalizedEmail = email.trim().toLowerCase();
        boolean exists = userJpaRepository.existsByEmail(normalizedEmail);

        log.debug("User existence check result for email {}: {}", normalizedEmail, exists);
        return exists;
    }

    @Override
    public Page<UserResponse> getAllUsers(int size, int page) {

        log.info("Fetching all users - page: {}, size: {}", page, size);

        Pageable pageable = Pageable.ofSize(size).withPage(page);
        Page<User> users = userJpaRepository.findAll(pageable);

        // Convert Page<User> to Page<UserResponse> using MapStruct
        return users.map(userMapper::toUserResponse);
    }
}

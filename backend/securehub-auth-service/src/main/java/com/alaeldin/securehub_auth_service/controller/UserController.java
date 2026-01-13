package com.alaeldin.securehub_auth_service.controller;

import com.alaeldin.securehub_auth_service.dto.request.UserRequest;
import com.alaeldin.securehub_auth_service.dto.resposne.EmailValidationResponse;
import com.alaeldin.securehub_auth_service.dto.resposne.UserResponse;
import com.alaeldin.securehub_auth_service.service.EmailValidationService;
import com.alaeldin.securehub_auth_service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@Tag(name = "User Controller", description = "APIs for managing users")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = {"http://localhost:4200", "http://127.0.0.1:4200"}, allowCredentials = "true")
public class UserController {

    private final UserService userService;
    private final EmailValidationService emailValidationService;

    @Operation(
            summary = "Get all users",
            description = "Endpoint to retrieve a paginated list of all users. Default page is 0 and default size is 10."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of users"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<Page<UserResponse>> getUsers(
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") @Min(0) int pageNumber,
            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(value = "size", defaultValue = "10") @Min(1) int pageSize
    ) {
        Page<UserResponse> userResponse = userService.getAllUsers(pageSize, pageNumber);
        return ResponseEntity.ok(userResponse);
    }

    @Operation(
            summary = "Get user by ID",
            description = "Endpoint to retrieve a user by their unique identifier (UUID format)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user"),
            @ApiResponse(responseCode = "400", description = "Invalid UUID format"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "User ID in UUID format", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
            @PathVariable("id") UUID id
    ) {
        UserResponse userResponse = userService.findByUserId(id);
        return ResponseEntity.ok(userResponse);
    }

    @Operation(
            summary = "Create new user",
            description = "Endpoint to create a new user in the system. Email must be unique. **Admin access required.**"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation failed"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
            @ApiResponse(responseCode = "409", description = "Email already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('Admin')")
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Parameter(description = "User creation request with required fields", required = true)
            @Valid @RequestBody UserRequest userRequest
    ) {
        // Create user and get the ID
        String userId = userService.createUser(userRequest);

        // Get the created user details
        UserResponse createdUser = userService.findByUserId(UUID.fromString(userId));

        // Build Location header URI
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(userId)
                .toUri();

        return ResponseEntity.created(location).body(createdUser);
    }

    @Operation(
            summary = "Update user",
            description = "Endpoint to update an existing user's information. Only provided fields will be updated. Email must be unique if changed."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request body, UUID format, or validation failed"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "Email already exists for another user"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "User ID in UUID format", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
            @PathVariable("id") UUID id,
            @Parameter(description = "User update request with fields to update", required = true)
            @Valid @RequestBody UserRequest userRequest
    ) {
        UserResponse updatedUser = userService.updateUser(id, userRequest);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(
            summary = "Delete user",
            description = "Endpoint to permanently delete a user from the system. Warning: This is a hard delete and cannot be undone. Consider deactivating the user (status = INACTIVE) instead for audit purposes. **Admin access required.**"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User successfully deleted - No content returned"),
            @ApiResponse(responseCode = "400", description = "Invalid UUID format"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('Admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "User ID in UUID format", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
            @PathVariable("id") UUID id
    ) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Validate email",
            description = "Endpoint to validate email using external service"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email validation completed"),
            @ApiResponse(responseCode = "400", description = "Invalid email format"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/validation/validate-email")
    public ResponseEntity<EmailValidationResponse> validateEmail(
            @Parameter(description = "Email address to validate", example = "user@example.com", required = true)
            @RequestParam("email") String email
    ) {
        try {
            EmailValidationResponse response = emailValidationService.validateEmail(email).get();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(
            summary = "Check email type validity",
            description = "Endpoint to check if email type is valid (PUBLIC or OFFICIAL)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email type check completed"),
            @ApiResponse(responseCode = "400", description = "Invalid email format"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/validation/check-email-type")
    public ResponseEntity<Boolean> checkEmailType(
            @Parameter(description = "Email address to check", example = "user@example.com", required = true)
            @RequestParam("email") String email
    ) {
        try {
            Boolean isValid = emailValidationService.isEmailTypeValid(email).get();
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            return ResponseEntity.ok(false);
        }
    }

    @Operation(
            summary = "Get email type",
            description = "Endpoint to get email type for a given email"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email type retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid email format"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/validation/email-type")
    public ResponseEntity<String> getEmailType(
            @Parameter(description = "Email address", example = "user@example.com", required = true)
            @RequestParam("email") String email
    ) {
        try {
            String emailType = emailValidationService.getEmailType(email).get();
            return ResponseEntity.ok(emailType);
        } catch (Exception e) {
            return ResponseEntity.ok("UNKNOWN");
        }
    }

}

package com.alaeldin.securehub_auth_service.dto.resposne;

import com.alaeldin.securehub_auth_service.constant.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Login response containing user information and authentication token")
public class LoginResponse {

    @Schema(description = "User unique identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "User full name", example = "System Administrator")
    private String name;

    @Schema(description = "User email address", example = "admin@securehub.com")
    private String email;

    @Schema(description = "User role", example = "Admin")
    private String role;

    @Schema(description = "User account status", example = "ACTIVE")
    private Status status;

    @Schema(description = "JWT authentication token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;

    @Schema(description = "Account creation timestamp", example = "2026-01-11T10:30:00")
    private LocalDateTime createdDate;

}

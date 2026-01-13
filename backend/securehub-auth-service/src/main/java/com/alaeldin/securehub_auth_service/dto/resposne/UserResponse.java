package com.alaeldin.securehub_auth_service.dto.resposne;

import com.alaeldin.securehub_auth_service.constant.Status;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Data Transfer Object for User responses.
 * Used to return user information to clients without exposing sensitive data like passwords.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponse {

    private UUID id;
    private String name;
    private String email;
    private String role;
    private Status status;
    private LocalDateTime createdDate;
}

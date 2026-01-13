package com.alaeldin.securehub_product_service.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Error response object returned when an API error occurs")
public class ApiErrorResponse {

    /**
     * Timestamp when the error occurred.
     */
    @Schema(description = "Timestamp when the error occurred", example = "2026-01-11T10:30:00")
    private LocalDateTime timestamp;

    /**
     * Human-readable error message.
     */
    @Schema(description = "Human-readable error message", example = "Invalid credentials provided")
    private String message;

    /**
     * Request path/URI where the error occurred.
     */
    @Schema(description = "Request path where the error occurred", example = "/api/v1/auth/login")
    private String path;

    /**
     * Application-specific error code.
     */
    @Schema(description = "Application-specific error code", example = "AUTH_001")
    private String errorCode;

    /**
     * HTTP status code (e.g., 400, 404, 500).
     */
    @Schema(description = "HTTP status code", example = "401")
    private int statusCode;

    @Schema(description = "Additional error details", example = "{\"email\": \"Email is required\"}")
    private Map<String, String> details;

    /**
     * Constructor without details (for simple errors).
     *
     * @param timestamp when the error occurred
     * @param message error message
     * @param path request path
     * @param errorCode error code
     * @param statusCode HTTP status code
     */
    public ApiErrorResponse(LocalDateTime timestamp, String message, String path,
                           String errorCode, int statusCode) {
        this.timestamp = timestamp;
        this.message = message;
        this.path = path;
        this.errorCode = errorCode;
        this.statusCode = statusCode;
    }
}

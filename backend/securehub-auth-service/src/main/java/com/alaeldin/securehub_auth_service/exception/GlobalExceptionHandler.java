package com.alaeldin.securehub_auth_service.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles ResourceNotFoundException (404 NOT FOUND).
     * Triggered when a requested resource (e.g., user, entity) is not found.
     *
     * @param ex the ResourceNotFoundException
     * @param request the HTTP request
     * @return ResponseEntity with error details and 404 status
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        log.warn("Resource not found: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ApiErrorResponse error = buildErrorResponse(
                ex.getMessage(),
                request.getRequestURI(),
                "RESOURCE_NOT_FOUND",
                HttpStatus.NOT_FOUND
        );

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    /**
     * Handles EmailAlreadyExistsException (409 CONFLICT).
     * Triggered when attempting to register with an email that already exists.
     *
     * @param ex the EmailAlreadyExistsException
     * @param request the HTTP request
     * @return ResponseEntity with error details and 409 status
     */
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleEmailAlreadyExists(
            EmailAlreadyExistsException ex,
            HttpServletRequest request) {

        log.warn("Email already exists: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ApiErrorResponse error = buildErrorResponse(
                ex.getMessage(),
                request.getRequestURI(),
                "EMAIL_ALREADY_EXISTS",
                HttpStatus.CONFLICT
        );

        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    /**
     * Handles MethodArgumentNotValidException (400 BAD REQUEST).
     * Triggered when @Valid annotation validation fails on request body DTOs.
     * Extracts field-level validation errors and returns them in a structured format.
     *
     * @param ex the MethodArgumentNotValidException
     * @param request the HTTP request
     * @return ResponseEntity with validation errors and 400 status
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        log.warn("Validation failed for request: {} - Path: {}",
                ex.getBindingResult().getObjectName(), request.getRequestURI());

        // Extract field errors
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String fieldName = error.getField();
            String errorMessage = error.getDefaultMessage();
            fieldErrors.put(fieldName, errorMessage);
            log.debug("Field validation error - Field: {}, Message: {}", fieldName, errorMessage);
        });

        String errorMessage = String.format("Validation failed for %d field(s)", fieldErrors.size());

        ApiErrorResponse error = buildErrorResponse(
                errorMessage,
                request.getRequestURI(),
                "VALIDATION_ERROR",
                HttpStatus.BAD_REQUEST
        );

        // Add field errors as details
        error.setDetails(fieldErrors);

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles ConstraintViolationException (400 BAD REQUEST).
     * Triggered when bean validation constraints are violated.
     *
     * @param ex the ConstraintViolationException
     * @param request the HTTP request
     * @return ResponseEntity with constraint violation details and 400 status
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        log.warn("Constraint violation: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        Map<String, String> violations = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        ConstraintViolation::getMessage
                ));

        ApiErrorResponse error = buildErrorResponse(
                "Constraint violation occurred",
                request.getRequestURI(),
                "CONSTRAINT_VIOLATION",
                HttpStatus.BAD_REQUEST
        );
        error.setDetails(violations);

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles AuthenticationException (401 UNAUTHORIZED).
     * Triggered when authentication fails (invalid credentials, missing auth, etc.).
     *
     * @param ex the AuthenticationException
     * @param request the HTTP request
     * @return ResponseEntity with error details and 401 status
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationException(
            AuthenticationException ex,
            HttpServletRequest request) {

        log.info("Authentication failed - Path: {} - Reason: {}",
                request.getRequestURI(), ex.getMessage());

        ApiErrorResponse error = buildErrorResponse(
                "Authentication failed. Please check your credentials.",
                request.getRequestURI(),
                "AUTHENTICATION_FAILED",
                HttpStatus.UNAUTHORIZED
        );

        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handles BadCredentialsException (401 UNAUTHORIZED).
     * Triggered when username or password is incorrect.
     *
     * @param ex the BadCredentialsException
     * @param request the HTTP request
     * @return ResponseEntity with error details and 401 status
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(
            BadCredentialsException ex,
            HttpServletRequest request) {

        log.warn("Invalid credentials attempt - Path: {}", request.getRequestURI());

        ApiErrorResponse error = buildErrorResponse(
                "Invalid username or password.",
                request.getRequestURI(),
                "INVALID_CREDENTIALS",
                HttpStatus.UNAUTHORIZED
        );

        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handles AccessDeniedException (403 FORBIDDEN).
     * Triggered when an authenticated user lacks sufficient permissions.
     *
     * @param ex the AccessDeniedException
     * @param request the HTTP request
     * @return ResponseEntity with error details and 403 status
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {

        log.warn("Access denied - Path: {} - Reason: {}",
                request.getRequestURI(), ex.getMessage());

        ApiErrorResponse error = buildErrorResponse(
                "You don't have permission to access this resource.",
                request.getRequestURI(),
                "ACCESS_DENIED",
                HttpStatus.FORBIDDEN
        );

        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }

    /**
     * Handles HttpRequestMethodNotSupportedException (405 METHOD NOT ALLOWED).
     * Triggered when request uses unsupported HTTP method (e.g., POST instead of GET).
     *
     * @param ex the HttpRequestMethodNotSupportedException
     * @param request the HTTP request
     * @return ResponseEntity with error details and 405 status
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {

        log.warn("HTTP method not supported: {} - Path: {} - Supported: {}",
                ex.getMethod(), request.getRequestURI(), ex.getSupportedHttpMethods());

        String message = String.format("HTTP method '%s' is not supported for this endpoint. Supported methods: %s",
                ex.getMethod(), ex.getSupportedHttpMethods());

        ApiErrorResponse error = buildErrorResponse(
                message,
                request.getRequestURI(),
                "METHOD_NOT_ALLOWED",
                HttpStatus.METHOD_NOT_ALLOWED
        );

        return new ResponseEntity<>(error, HttpStatus.METHOD_NOT_ALLOWED);
    }

    /**
     * Handles HttpMediaTypeNotSupportedException (415 UNSUPPORTED MEDIA TYPE).
     * Triggered when request Content-Type is not supported (e.g., XML instead of JSON).
     *
     * @param ex the HttpMediaTypeNotSupportedException
     * @param request the HTTP request
     * @return ResponseEntity with error details and 415 status
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request) {

        log.warn("Media type not supported: {} - Path: {} - Supported: {}",
                ex.getContentType(), request.getRequestURI(), ex.getSupportedMediaTypes());

        String message = String.format("Media type '%s' is not supported. Supported types: %s",
                ex.getContentType(), ex.getSupportedMediaTypes());

        ApiErrorResponse error = buildErrorResponse(
                message,
                request.getRequestURI(),
                "UNSUPPORTED_MEDIA_TYPE",
                HttpStatus.UNSUPPORTED_MEDIA_TYPE
        );

        return new ResponseEntity<>(error, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    /**
     * Handles MissingServletRequestParameterException (400 BAD REQUEST).
     * Triggered when a required request parameter is missing.
     *
     * @param ex the MissingServletRequestParameterException
     * @param request the HTTP request
     * @return ResponseEntity with error details and 400 status
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {

        log.warn("Missing required parameter: {} - Path: {}",
                ex.getParameterName(), request.getRequestURI());

        String message = String.format("Required parameter '%s' of type '%s' is missing",
                ex.getParameterName(), ex.getParameterType());

        ApiErrorResponse error = buildErrorResponse(
                message,
                request.getRequestURI(),
                "MISSING_PARAMETER",
                HttpStatus.BAD_REQUEST
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }


    /**
     * Handles all uncaught exceptions (500 INTERNAL SERVER ERROR).
     * This is the fallback handler for any exception not specifically handled above.
     *
     * <p><strong>Security Note:</strong> Returns a generic error message to clients to avoid
     * information leakage. Full exception details are logged server-side for debugging.</p>
     *
     * @param ex the Exception
     * @param request the HTTP request
     * @return ResponseEntity with generic error message and 500 status
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGlobalException(
            Exception ex,
            HttpServletRequest request) {

        // Log full exception details server-side (including stack trace)
        log.error("Unexpected error occurred - Path: {} - Exception: {}",
                request.getRequestURI(), ex.getClass().getName(), ex);

        // Return generic message to client (avoid information leakage)
        ApiErrorResponse error = buildErrorResponse(
                "An unexpected error occurred. Please contact support if the problem persists.",
                request.getRequestURI(),
                "INTERNAL_SERVER_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR
        );

        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Helper method to build ApiErrorResponse with common fields.
     * Reduces code duplication across exception handlers.
     *
     * @param message the error message
     * @param path the request path
     * @param errorCode the error code
     * @param status the HTTP status
     * @return constructed ApiErrorResponse
     */
    private ApiErrorResponse buildErrorResponse(
            String message,
            String path,
            String errorCode,
            HttpStatus status) {

        return new ApiErrorResponse(
                LocalDateTime.now(),
                message,
                path,
                errorCode,
                status.value()
        );
    }
}

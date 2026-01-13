package com.alaeldin.securehub_auth_service.service.impl;

import com.alaeldin.securehub_auth_service.dto.resposne.EmailValidationResponse;
import com.alaeldin.securehub_auth_service.service.EmailValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailValidationServiceImpl implements EmailValidationService {

    private final WebClient webClient;

    @Value("${external.service.email-validation.timeout:5}")
    private int timeoutSeconds;

    @Value("${external.service.email-validation.endpoint:/api/v1/users}")
    private String emailValidationEndpoint;

    /**
     * Validates email by calling external service
     *
     * @param email the email to validate
     * @return EmailValidationResponse containing validation result
     */
    @Override
    @Async
    public CompletableFuture<EmailValidationResponse> validateEmail(String email) {
        log.info("Validating email: {}", email);

        try {
            Mono<EmailValidationResponse> responseMono = webClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path(emailValidationEndpoint)
                            .queryParam("email", email)
                            .build())
                    .retrieve()
                    .bodyToMono(EmailValidationResponse.class)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .doOnSuccess(response -> log.info("Email validation successful for: {}, found {} users", email, response != null ? response.getCount() : 0))
                    .doOnError(error -> log.error("Email validation failed for: {} - Error: {}", email, error.getMessage()));

            EmailValidationResponse response = responseMono.block();

            if (response == null) {
                log.warn("Received null response for email validation: {}", email);
                return CompletableFuture.completedFuture(createEmptyResponse());
            }

            return CompletableFuture.completedFuture(response);

        } catch (WebClientException e) {
            log.error("WebClient error during email validation for: {} - Error: {}", email, e.getMessage());
            return CompletableFuture.completedFuture(createErrorResponse());
        } catch (Exception e) {
            log.error("Unexpected error during email validation for: {} - Error: {}", email, e.getMessage());
            return CompletableFuture.completedFuture(createErrorResponse());
        }
    }

    /**
     * Checks if email type is valid (PUBLIC or OFFICIAL)
     *
     * @param email the email to check
     * @return true if email type is valid, false otherwise
     */
    @Override
    @Async
    public CompletableFuture<Boolean> isEmailTypeValid(String email) {
        log.info("Checking email type validity for: {}", email);

        return validateEmail(email)
                .thenApply(response -> {
                    if (response == null || !response.isSuccess() || response.getData().isEmpty()) {
                        log.warn("No valid email data found for: {}", email);
                        return false;
                    }

                    // Check if the specific email exists in the response and has valid type
                    boolean isValid = response.getData().stream()
                            .filter(userInfo -> email.equalsIgnoreCase(userInfo.getEmail()))
                            .anyMatch(userInfo -> "PUBLIC".equalsIgnoreCase(userInfo.getEmailType()) ||
                                                "OFFICIAL".equalsIgnoreCase(userInfo.getEmailType()));

                    log.info("Email type validation result for {}: {}", email, isValid);
                    return isValid;
                })
                .exceptionally(throwable -> {
                    log.error("Error checking email type validity for: {} - Error: {}", email, throwable.getMessage());
                    return false;
                });
    }

    /**
     * Gets email type for a given email
     *
     * @param email the email to check
     * @return the email type (PUBLIC, OFFICIAL, or UNKNOWN)
     */
    @Override
    @Async
    public CompletableFuture<String> getEmailType(String email) {
        log.info("Getting email type for: {}", email);

        return validateEmail(email)
                .thenApply(response -> {
                    if (response == null || !response.isSuccess() || response.getData().isEmpty()) {
                        log.warn("No email data found for: {}", email);
                        return "UNKNOWN";
                    }

                    // Find the specific email and return its type
                    String emailType = response.getData().stream()
                            .filter(userInfo -> email.equalsIgnoreCase(userInfo.getEmail()))
                            .map(EmailValidationResponse.UserEmailInfo::getEmailType)
                            .findFirst()
                            .orElse("UNKNOWN");

                    log.info("Email type for {}: {}", email, emailType);
                    return emailType;
                })
                .exceptionally(throwable -> {
                    log.error("Error getting email type for: {} - Error: {}", email, throwable.getMessage());
                    return "UNKNOWN";
                });
    }

    /**
     * Creates an empty response when service call fails
     */
    private EmailValidationResponse createEmptyResponse() {
        return EmailValidationResponse.builder()
                .success(false)
                .count(0)
                .data(java.util.Collections.emptyList())
                .build();
    }

    /**
     * Creates an error response when service call fails
     */
    private EmailValidationResponse createErrorResponse() {
        return EmailValidationResponse.builder()
                .success(false)
                .count(0)
                .data(java.util.Collections.emptyList())
                .build();
    }
}

package com.alaeldin.securehub_auth_service.service;

import com.alaeldin.securehub_auth_service.dto.resposne.EmailValidationResponse;

import java.util.concurrent.CompletableFuture;

public interface EmailValidationService {

    /**
     * Validates email by calling external service
     *
     * @param email the email to validate
     * @return EmailValidationResponse containing validation result
     */
    CompletableFuture<EmailValidationResponse> validateEmail(String email);

    /**
     * Checks if email type is valid (PUBLIC or OFFICIAL)
     *
     * @param email the email to check
     * @return true if email type is valid, false otherwise
     */
    CompletableFuture<Boolean> isEmailTypeValid(String email);


    CompletableFuture<String> getEmailType(String email);
}

package com.alaeldin.securehub_auth_service.service.impl;

import com.alaeldin.securehub_auth_service.dto.resposne.EmailValidationResponse;
import com.alaeldin.securehub_auth_service.service.EmailValidationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailValidationServiceImplTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private EmailValidationServiceImpl emailValidationService;

    @Test
    void testValidateEmail_Success() throws ExecutionException, InterruptedException {
        // Given
        String email = "ahmed@gmail.com";
        EmailValidationResponse mockResponse = EmailValidationResponse.builder()
                .success(true)
                .count(1)
                .data(Arrays.asList(
                        EmailValidationResponse.UserEmailInfo.builder()
                                .name("Ahmed Ali")
                                .email("ahmed@gmail.com")
                                .emailType("PUBLIC")
                                .build()
                ))
                .build();

        // Mock WebClient chain
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(String.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(EmailValidationResponse.class)).thenReturn(Mono.just(mockResponse));

        // When
        CompletableFuture<EmailValidationResponse> result = emailValidationService.validateEmail(email);
        EmailValidationResponse response = result.get();

        // Then
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(1, response.getCount());
        assertEquals("ahmed@gmail.com", response.getData().get(0).getEmail());
        assertEquals("PUBLIC", response.getData().get(0).getEmailType());
    }

    @Test
    void testIsEmailTypeValid_ValidEmail() throws ExecutionException, InterruptedException {
        // Given
        String email = "ahmed@gmail.com";
        EmailValidationResponse mockResponse = EmailValidationResponse.builder()
                .success(true)
                .count(1)
                .data(Arrays.asList(
                        EmailValidationResponse.UserEmailInfo.builder()
                                .name("Ahmed Ali")
                                .email("ahmed@gmail.com")
                                .emailType("PUBLIC")
                                .build()
                ))
                .build();

        // Mock WebClient chain
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(String.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(EmailValidationResponse.class)).thenReturn(Mono.just(mockResponse));

        // When
        CompletableFuture<Boolean> result = emailValidationService.isEmailTypeValid(email);
        Boolean isValid = result.get();

        // Then
        assertTrue(isValid);
    }

    @Test
    void testGetEmailType_Success() throws ExecutionException, InterruptedException {
        // Given
        String email = "sara@company.com";
        EmailValidationResponse mockResponse = EmailValidationResponse.builder()
                .success(true)
                .count(1)
                .data(Arrays.asList(
                        EmailValidationResponse.UserEmailInfo.builder()
                                .name("Sara Mohamed")
                                .email("sara@company.com")
                                .emailType("OFFICIAL")
                                .build()
                ))
                .build();

        // Mock WebClient chain
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(String.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(EmailValidationResponse.class)).thenReturn(Mono.just(mockResponse));

        // When
        CompletableFuture<String> result = emailValidationService.getEmailType(email);
        String emailType = result.get();

        // Then
        assertEquals("OFFICIAL", emailType);
    }
}

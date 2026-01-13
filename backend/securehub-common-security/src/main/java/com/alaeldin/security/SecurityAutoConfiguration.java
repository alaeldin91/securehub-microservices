package com.alaeldin.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;


@Configuration
@ComponentScan(basePackages = "com.alaeldin.security")
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityAutoConfiguration {

    /**
     * Creates the JwtAuthenticationFilter
     *
     * @param jwtTokenProvider the JWT token provider
     * @param jwtProperties the JWT properties
     * @return configured JwtAuthenticationFilter
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(
            JwtTokenProvider jwtTokenProvider,
            JwtProperties jwtProperties) {
        return new JwtAuthenticationFilter(jwtTokenProvider, jwtProperties);
    }
}


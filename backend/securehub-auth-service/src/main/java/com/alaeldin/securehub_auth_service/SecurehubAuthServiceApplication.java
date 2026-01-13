package com.alaeldin.securehub_auth_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
		"com.alaeldin.securehub_auth_service",
		"com.alaeldin.security"
})
public class SecurehubAuthServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecurehubAuthServiceApplication.class, args);
	}

}

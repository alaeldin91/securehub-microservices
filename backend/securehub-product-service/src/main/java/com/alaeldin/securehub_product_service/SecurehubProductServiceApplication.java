package com.alaeldin.securehub_product_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
		"com.alaeldin.securehub_product_service",
		"com.alaeldin.security"
})
public class SecurehubProductServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecurehubProductServiceApplication.class, args);
	}

}

package com.Swapnanil.bibliophy_backend;

import com.Swapnanil.bibliophy_backend.authentication.security.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)

public class BibliophyBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BibliophyBackendApplication.class, args);
	}

}

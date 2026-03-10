package com.eshop.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Eshop Authentication Service.
 *
 * <p>Bootstraps the Spring Boot application context for the eshop-auth module,
 * which provides JWT-based authentication and token management for the Eshop platform.</p>
 */
@SpringBootApplication
public class EshopAuthApplication {

    /**
     * Launches the Spring Boot application.
     *
     * @param args command-line arguments passed at startup
     */
    public static void main(String[] args) {
        SpringApplication.run(EshopAuthApplication.class, args);
    }
}

package com.revature;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the RecipeHub Spring Boot application.
 * Starts an embedded Tomcat server on port 8081 (see application.properties).
 */
@SpringBootApplication
public class RecipeHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecipeHubApplication.class, args);
    }
}

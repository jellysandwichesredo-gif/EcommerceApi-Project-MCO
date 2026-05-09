package com.ws101.castante.EcommerceApi.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web configuration class for Spring MVC.
 * 
 * Configures Cross-Origin Resource Sharing (CORS) to allow the frontend
 * running on localhost:5500 to communicate with the backend API on localhost:8080.
 * 
 * @author Gabriel Castante
 * @version 1.0
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Adds CORS mappings to allow cross-origin requests from the frontend.
     * 
     * Configuration details:
     * - Allowed origins: http://localhost:5500 (Live Server or other frontend port)
     * - Allowed methods: GET, POST, PUT, DELETE, PATCH, OPTIONS
     * - Allowed headers: Authorization, Content-Type
     * - Allow credentials: true (for cookie-based authentication if needed)
     * - Max age: 3600 seconds (1 hour) for preflight cache
     * 
     * @param registry the CORS registry to add mappings to
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5500")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type")
                .allowCredentials(true)
                .maxAge(3600);
    }
}

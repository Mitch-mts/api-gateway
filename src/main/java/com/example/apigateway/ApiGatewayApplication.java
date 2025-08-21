package com.example.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway Application
 * 
 * This is the main entry point for the API Gateway application.
 * The @EnableDiscoveryClient annotation enables service discovery with Eureka.
 * 
 * The gateway acts as a single entry point for all client requests and routes
 * them to appropriate microservices based on the configured routes.
 * 
 * Features:
 * - Service discovery via Eureka
 * - Dynamic routing to microservices
 * - Load balancing
 * - CORS support
 * - Request logging
 * - Error handling and fallbacks
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}

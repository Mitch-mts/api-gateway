package com.example.apigateway.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Fallback Controller for Circuit Breaker
 * 
 * This controller provides fallback responses when services are unavailable.
 * It's configured in the gateway routes to handle service failures gracefully.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    private static final Logger logger = LoggerFactory.getLogger(FallbackController.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Generic fallback for any service
     */
    @GetMapping("/{service-name}")
    public Mono<ResponseEntity<Map<String, Object>>> fallback(@PathVariable("service-name") String serviceName) {
        logger.warn("Fallback triggered for service: {}", serviceName);
        
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now().format(formatter));
        response.put("status", "SERVICE_UNAVAILABLE");
        response.put("message", "Service " + serviceName + " is currently unavailable");
        response.put("service", serviceName);
        response.put("fallback", true);
        response.put("suggestion", "Please try again later or contact support");
        
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response));
    }

    /**
     * Specific fallback for service A
     */
    @GetMapping("/api-interceptor")
    public Mono<ResponseEntity<Map<String, Object>>> apiInterceptorFallback() {
        logger.warn("Fallback triggered for API-INTERCEPTOR");

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now().format(formatter));
        response.put("status", "SERVICE_UNAVAILABLE");
        response.put("message", "API Interceptor Service is currently unavailable");
        response.put("service", "API-INTERCEPTOR");
        response.put("fallback", true);
        response.put("suggestion", "Please try again later or contact support");

        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response));
    }

    /**
     * Specific fallback for service B
     */
    @GetMapping("/service-b")
    public Mono<ResponseEntity<Map<String, Object>>> serviceBFallback() {
        logger.warn("Fallback triggered for SERVICE-B");
        
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now().format(formatter));
        response.put("status", "SERVICE_UNAVAILABLE");
        response.put("message", "Service B is currently unavailable");
        response.put("service", "SERVICE-B");
        response.put("fallback", true);
        response.put("suggestion", "Please try again later or contact support");
        
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response));
    }

    /**
     * Specific fallback for user service
     */
    @GetMapping("/user-service")
    public Mono<ResponseEntity<Map<String, Object>>> userServiceFallback() {
        logger.warn("Fallback triggered for USER-SERVICE");
        
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now().format(formatter));
        response.put("status", "SERVICE_UNAVAILABLE");
        response.put("message", "User Service is currently unavailable");
        response.put("service", "USER-SERVICE");
        response.put("fallback", true);
        response.put("suggestion", "Please try again later or contact support");
        
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response));
    }
}

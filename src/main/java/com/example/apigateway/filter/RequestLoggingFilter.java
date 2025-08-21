package com.example.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Custom Gateway Filter for Request Logging
 * 
 * This filter logs all incoming requests with detailed information including:
 * - Request timestamp
 * - HTTP method
 * - Request path
 * - Query parameters
 * - Headers
 * - Processing time
 */
@Component
public class RequestLoggingFilter extends AbstractGatewayFilterFactory<RequestLoggingFilter.Config> {

    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public RequestLoggingFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            long startTime = System.currentTimeMillis();
            String timestamp = LocalDateTime.now().format(formatter);
            
            // Log request details
            logger.info("=== Incoming Request ===");
            logger.info("Timestamp: {}", timestamp);
            logger.info("Method: {}", exchange.getRequest().getMethod());
            logger.info("Path: {}", exchange.getRequest().getPath());
            logger.info("Query: {}", exchange.getRequest().getQueryParams());
            logger.info("Headers: {}", exchange.getRequest().getHeaders());
            logger.info("Remote Address: {}", exchange.getRequest().getRemoteAddress());
            
            return chain.filter(exchange)
                    .then(Mono.fromRunnable(() -> {
                        long endTime = System.currentTimeMillis();
                        long duration = endTime - startTime;
                        
                        // Log response details
                        logger.info("=== Response ===");
                        logger.info("Status: {}", exchange.getResponse().getStatusCode());
                        logger.info("Processing Time: {}ms", duration);
                        logger.info("=== End Request ===\n");
                    }));
        };
    }

    public static class Config {
        // Configuration properties can be added here if needed
    }
}

package com.example.apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Basic test class for API Gateway Application
 * 
 * This test ensures that the Spring context can be loaded successfully
 * with the API Gateway configuration.
 */
@SpringBootTest
@TestPropertySource(properties = {
    "eureka.client.service-url.defaultZone=http://localhost:8761/eureka/",
    "spring.cloud.gateway.discovery.locator.enabled=false"
})
class ApiGatewayApplicationTests {

    @Test
    void contextLoads() {
        // This test will pass if the Spring context loads successfully
        // with the API Gateway configuration
    }
}

# API Gateway

A Spring Cloud Gateway application that acts as a single entry point for a microservices architecture. The gateway provides routing, load balancing, CORS support, request logging, and error handling with circuit breaker fallbacks.

## Features

- **Service Discovery**: Integrated with Eureka Server for dynamic service discovery
- **Dynamic Routing**: Routes requests to appropriate microservices based on path patterns
- **Load Balancing**: Automatic load balancing across service instances
- **CORS Support**: Global CORS configuration for cross-origin requests
- **Request Logging**: Detailed logging of all incoming requests and responses
- **Error Handling**: Circuit breaker pattern with fallback responses
- **Health Monitoring**: Actuator endpoints for monitoring and metrics
- **Static Routes**: Support for both Eureka-based and static URL routing

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Spring Boot 3.2.0
- Spring Cloud 2023.0.0
- Eureka Server running on port 8761

## Project Structure

```
api-gateway/
├── src/
│   ├── main/
│   │   ├── java/com/example/apigateway/
│   │   │   ├── ApiGatewayApplication.java
│   │   │   ├── filter/
│   │   │   │   └── RequestLoggingFilter.java
│   │   │   └── controller/
│   │   │       └── FallbackController.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/com/example/apigateway/
│           └── ApiGatewayApplicationTests.java
├── pom.xml
└── README.md
```

## Configuration

### Server Configuration
- **Port**: 8080
- **Application Name**: api-gateway
- **Eureka Integration**: Enabled with auto-discovery

### Routing Configuration

#### Eureka-based Routes (Load Balanced)
- `/service-a/**` → `lb://SERVICE-A`
- `/service-b/**` → `lb://SERVICE-B`
- `/users/**` → `lb://USER-SERVICE`

#### Static Routes
- `/external/**` → `https://api.external.com`
- `/health/**` → `http://localhost:8080`

### Circuit Breaker Configuration
- **Sliding Window Size**: 10 requests
- **Minimum Calls**: 5 before circuit breaker activates
- **Failure Rate Threshold**: 50%
- **Wait Duration**: 10 seconds in open state

## Building the Application

### Using Maven
```bash
# Clean and compile
mvn clean compile

# Package the application
mvn clean package

# Run tests
mvn test
```

### Using Maven Wrapper (if available)
```bash
# Clean and compile
./mvnw clean compile

# Package the application
./mvnw clean package

# Run tests
./mvnw test
```

## Running the Application

### Option 1: Using Maven
```bash
mvn spring-boot:run
```

### Option 2: Using Maven Wrapper
```bash
./mvnw spring-boot:run
```

### Option 3: Using Java JAR
```bash
# First build the application
mvn clean package

# Then run the JAR file
java -jar target/api-gateway-1.0.0.jar
```

## Accessing the Application

Once the application is running, you can access:

- **Gateway**: http://localhost:8080
- **Health Check**: http://localhost:8080/actuator/health
- **Gateway Info**: http://localhost:8080/actuator/gateway
- **Metrics**: http://localhost:8080/actuator/metrics

## Adding New Routes

### 1. Eureka-based Route (Recommended)
Add to `application.yml` under `spring.cloud.gateway.routes`:

```yaml
- id: new-service-route
  uri: lb://NEW-SERVICE-NAME
  predicates:
    - Path=/new-service/**
  filters:
    - StripPrefix=1
    - name: RequestLoggingFilter
    - name: CircuitBreaker
      args:
        name: new-service-circuit-breaker
        fallbackUri: forward:/fallback/new-service
```

### 2. Static Route
```yaml
- id: external-service-route
  uri: https://external-service.com
  predicates:
    - Path=/external-service/**
  filters:
    - StripPrefix=1
    - name: RequestLoggingFilter
```

### 3. Add Circuit Breaker Configuration
Add to `resilience4j.circuitbreaker.instances`:

```yaml
new-service-circuit-breaker:
  sliding-window-size: 10
  minimum-number-of-calls: 5
  failure-rate-threshold: 50
  wait-duration-in-open-state: 10000
```

### 4. Add Fallback Method
Add to `FallbackController.java`:

```java
@GetMapping("/new-service")
public Mono<ResponseEntity<Map<String, Object>>> newServiceFallback() {
    // Implementation similar to existing fallbacks
}
```

## Testing Routes

### Test Service A Route
```bash
curl http://localhost:8080/service-a/health
```

### Test Service B Route
```bash
curl http://localhost:8080/service-b/api/data
```

### Test User Service Route
```bash
curl http://localhost:8080/users/profile
```

### Test Fallback (when service is down)
```bash
# The fallback will be triggered automatically when circuit breaker opens
curl http://localhost:8080/service-a/health
```

## Monitoring and Health Checks

### Actuator Endpoints
- **Health**: `/actuator/health` - Application health status
- **Info**: `/actuator/info` - Application information
- **Gateway**: `/actuator/gateway` - Gateway route information
- **Metrics**: `/actuator/metrics` - Application metrics

### Circuit Breaker Status
Monitor circuit breaker status through logs and metrics. The gateway will automatically route to fallback endpoints when services are unavailable.

## Logging

### Request Logging
All incoming requests are logged with:
- Timestamp
- HTTP method
- Request path
- Query parameters
- Headers
- Remote address
- Processing time
- Response status

### Log Levels
- `org.springframework.cloud.gateway`: DEBUG
- `org.springframework.web.reactive`: DEBUG
- `com.example.apigateway`: DEBUG
- `reactor.netty`: DEBUG

## CORS Configuration

Global CORS is configured to allow:
- All origins (`*`)
- All HTTP methods
- All headers
- Credentials
- Max age: 3600 seconds

## Troubleshooting

### Common Issues

1. **Eureka Connection Failed**
   - Ensure Eureka Server is running on port 8761
   - Check network connectivity
   - Verify Eureka client configuration

2. **Route Not Found**
   - Check route configuration in `application.yml`
   - Verify service names in Eureka
   - Check predicate patterns

3. **Circuit Breaker Not Working**
   - Verify Resilience4j configuration
   - Check fallback URI configuration
   - Ensure fallback controller methods exist

4. **CORS Issues**
   - Verify CORS configuration in `application.yml`
   - Check browser console for CORS errors
   - Ensure proper headers are set

### Debug Mode
To enable debug mode, add to `application.yml`:
```yaml
logging:
  level:
    root: DEBUG
```

## Development

### Adding Custom Filters
1. Create a new filter class extending `AbstractGatewayFilterFactory`
2. Implement the `apply` method
3. Add the filter to route configurations
4. Test thoroughly

### Adding New Controllers
1. Create controller classes in the `controller` package
2. Use `@RestController` and appropriate request mappings
3. Return `Mono` or `Flux` for reactive responses
4. Add proper error handling

## Performance Considerations

- **Circuit Breaker**: Configure appropriate thresholds for your use case
- **Logging**: Consider log level in production environments
- **Caching**: Implement caching for frequently accessed routes
- **Monitoring**: Use metrics to identify performance bottlenecks

## Security

- **CORS**: Configure appropriate origins for production
- **Authentication**: Consider adding authentication filters
- **Rate Limiting**: Implement rate limiting for API protection
- **HTTPS**: Use HTTPS in production environments

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For issues and questions:
- Check the troubleshooting section
- Review Spring Cloud Gateway documentation
- Open an issue in the repository

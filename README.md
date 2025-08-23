# API Gateway Application

## Overview

The API Gateway is a Spring Cloud Gateway-based application that serves as a single entry point for all client requests in a microservices architecture. It provides intelligent routing, load balancing, circuit breaking, and monitoring capabilities for distributed systems.

## 🚀 Features

### Core Functionality
- **Service Discovery**: Automatic service discovery via Netflix Eureka
- **Dynamic Routing**: Intelligent routing to microservices based on path patterns
- **Load Balancing**: Client-side load balancing using Spring Cloud LoadBalancer
- **Circuit Breaker**: Fault tolerance with Resilience4j circuit breaker patterns
- **Request Logging**: Comprehensive logging of all incoming requests and responses
- **Fallback Handling**: Graceful degradation when services are unavailable
- **CORS Support**: Global CORS configuration for cross-origin requests

### Monitoring & Observability
- **Spring Boot Actuator**: Health checks, metrics, and application information
- **Prometheus Metrics**: Export of metrics for monitoring systems
- **Request Tracing**: Detailed logging with timestamps and processing times
- **Health Endpoints**: Service health monitoring and status reporting

## 🏗️ Architecture

### Technology Stack
- **Java 17**: Modern Java runtime
- **Spring Boot 3.2.0**: Application framework
- **Spring Cloud Gateway**: API Gateway implementation
- **Spring Cloud 2023.0.0**: Cloud-native features
- **Netflix Eureka**: Service discovery and registration
- **Resilience4j**: Circuit breaker and fault tolerance
- **WebFlux**: Reactive programming model

### Component Structure
```
src/main/java/com/example/apigateway/
├── ApiGatewayApplication.java          # Main application class
├── controller/
│   └── FallbackController.java        # Circuit breaker fallbacks
└── filter/
    └── RequestLoggingFilter.java      # Custom request logging
```

## 📋 Configuration

### Application Properties
- **Port**: 8080
- **Service Name**: api-gateway
- **Eureka Server**: http://localhost:8762/eureka/
- **Discovery**: Enabled with lowercase service IDs

### Gateway Routes

#### Service-Based Routes (Load Balanced)
| Route ID | Service | Path Pattern | Circuit Breaker |
|----------|---------|--------------|-----------------|
| `api-interceptor-route` | API-INTERCEPTOR | `/api-interceptor/**` | `api-interceptor-circuit-breaker` |
| `appointments-route` | APPOINTMENTS | `/appointments/**` | `appointments-circuit-breaker` |
| `user-service-route` | USER-SERVICE | `/users/**` | `user-service-circuit-breaker` |

#### Static Routes
| Route ID | URI | Path Pattern | Purpose |
|----------|-----|--------------|---------|
| `external-api-route` | https://api.external.com | `/external/**` | External API proxy |
| `health-check-route` | http://localhost:8080 | `/health/**` | Health monitoring |

### Circuit Breaker Configuration
- **Sliding Window Size**: 10 requests
- **Minimum Calls**: 5 before circuit opens
- **Failure Rate Threshold**: 50%
- **Wait Duration**: 10 seconds in open state

### CORS Configuration
- **Allowed Origins**: localhost:3000, 3001, 4200, 8080
- **Allowed Methods**: All HTTP methods
- **Allowed Headers**: All headers
- **Max Age**: 3600 seconds

## 🔧 Usage

### Starting the Application
```bash
# Build the application
mvn clean package

# Run the application
java -jar target/api-gateway-1.0.0.jar

# Or using Maven
mvn spring-boot:run
```

### Accessing the Gateway
- **Gateway URL**: http://localhost:8080
- **Actuator Endpoints**: http://localhost:8080/actuator
- **Health Check**: http://localhost:8080/actuator/health
- **Gateway Info**: http://localhost:8080/actuator/gateway

### Example Requests
```bash
# Route to API Interceptor service
curl http://localhost:8080/api-interceptor/some-endpoint

# Route to User Service
curl http://localhost:8080/users/profile

# Route to Appointments service
curl http://localhost:8080/appointments/schedule

# Health check
curl http://localhost:8080/actuator/health
```

## 📊 Monitoring

### Actuator Endpoints
- `/actuator/health` - Application health status
- `/actuator/info` - Application information
- `/actuator/gateway` - Gateway route information
- `/actuator/metrics` - Application metrics

### Logging
- **Level**: DEBUG for gateway and application components
- **Format**: Timestamp-based logging with request/response details
- **Custom Filter**: RequestLoggingFilter for comprehensive request tracking

## 🛡️ Fault Tolerance

### Circuit Breaker Pattern
The application implements circuit breaker patterns using Resilience4j:
- **Closed State**: Normal operation, requests pass through
- **Open State**: Circuit open, requests fail fast
- **Half-Open State**: Limited requests allowed to test recovery

### Fallback Mechanisms
- **Generic Fallback**: `/fallback/{service-name}` for any service
- **Service-Specific Fallbacks**: Dedicated endpoints for major services
- **Graceful Degradation**: Informative error messages with suggestions

## 🔍 Development

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Eureka Server running on port 8762

### Building
```bash
mvn clean compile
mvn clean package
mvn clean install
```

### Testing
```bash
mvn test
```

## 📁 Project Structure
```
api-gateway/
├── pom.xml                           # Maven configuration
├── README.md                         # This documentation
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/apigateway/
│   │   │       ├── ApiGatewayApplication.java
│   │   │       ├── controller/
│   │   │       │   └── FallbackController.java
│   │   │       └── filter/
│   │   │           └── RequestLoggingFilter.java
│   │   └── resources/
│   │       └── application.yml       # Application configuration
│   └── test/
│       └── java/
│           └── com/example/apigateway/
│               └── ApiGatewayApplicationTests.java
└── target/                           # Build output
```

## 🌐 Integration

### Service Discovery
- **Eureka Client**: Automatically registers with Eureka server
- **Service Lookup**: Dynamic service discovery for load balancing
- **Health Checks**: Regular health monitoring of registered services

### Load Balancing
- **Client-Side**: Spring Cloud LoadBalancer integration
- **Round-Robin**: Default load balancing strategy
- **Service Instances**: Automatic instance selection

## 📈 Performance

### Reactive Architecture
- **WebFlux**: Non-blocking I/O for high concurrency
- **Reactor**: Reactive streams for efficient resource usage
- **Async Processing**: Concurrent request handling

### Optimization Features
- **Request Logging**: Minimal overhead with configurable levels
- **Circuit Breaker**: Fast failure detection and recovery
- **Connection Pooling**: Efficient resource management

## 🔐 Security Considerations

### CORS Configuration
- **Origin Control**: Restricted to specified domains
- **Method Restrictions**: Configurable HTTP method allowances
- **Header Management**: Controlled header exposure

### Request Validation
- **Path Validation**: Route-based request filtering
- **Service Discovery**: Validated service endpoints
- **Error Handling**: Secure error message exposure

## 🚨 Troubleshooting

### Common Issues
1. **Service Unavailable**: Check Eureka server connectivity
2. **Circuit Breaker Open**: Monitor service health and failure rates
3. **Routing Failures**: Verify route configurations and service names
4. **CORS Errors**: Check allowed origins and methods

### Debug Information
- **Logging**: Enable DEBUG level for detailed information
- **Actuator**: Use `/actuator/gateway` for route information
- **Health Checks**: Monitor `/actuator/health` for service status

## 📚 Additional Resources

- [Spring Cloud Gateway Documentation](https://spring.io/projects/spring-cloud-gateway)
- [Spring Cloud Reference](https://docs.spring.io/spring-cloud/docs/current/reference/html/)
- [Resilience4j Documentation](https://resilience4j.readme.io/)
- [Netflix Eureka Documentation](https://github.com/Netflix/eureka/wiki)

## 🤝 Contributing

This API Gateway is designed as a foundation for microservices architectures. Contributions and improvements are welcome through:
- Code reviews
- Feature requests
- Bug reports
- Documentation improvements

## 📄 License

This project is part of a microservices architecture demonstration and follows standard open-source licensing practices.

# API Gateway - API Documentation

## Overview

This document provides comprehensive API documentation for the Spring Cloud Gateway application, including all available endpoints, request/response formats, and usage examples.

## Base URL

```
http://localhost:8080
```

## 🔌 Gateway Routes

### Service-Based Routes

#### 1. API Interceptor Service
- **Base Path**: `/api-interceptor/**`
- **Service**: `API-INTERCEPTOR`
- **Load Balancing**: Enabled
- **Circuit Breaker**: `api-interceptor-circuit-breaker`

**Example Requests:**
```bash
# Health check
GET /api-interceptor/health

# API endpoint
GET /api-interceptor/api/v1/data

# POST request
POST /api-interceptor/api/v1/process
Content-Type: application/json

{
  "data": "example"
}
```

#### 2. Appointments Service
- **Base Path**: `/appointments/**`
- **Service**: `APPOINTMENTS`
- **Load Balancing**: Enabled
- **Circuit Breaker**: `appointments-circuit-breaker`

**Example Requests:**
```bash
# Get appointments
GET /appointments/api/v1/appointments

# Create appointment
POST /appointments/api/v1/appointments
Content-Type: application/json

{
  "patientId": "12345",
  "doctorId": "67890",
  "dateTime": "2024-01-15T10:00:00Z",
  "reason": "Checkup"
}

# Get specific appointment
GET /appointments/api/v1/appointments/{id}
```

#### 3. User Service
- **Base Path**: `/users/**`
- **Service**: `USER-SERVICE`
- **Load Balancing**: Enabled
- **Circuit Breaker**: `user-service-circuit-breaker`

**Example Requests:**
```bash
# Get users
GET /users/api/v1/users

# Get user by ID
GET /users/api/v1/users/{id}

# Create user
POST /users/api/v1/users
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe"
}

# Update user
PUT /users/api/v1/users/{id}
Content-Type: application/json

{
  "email": "john.updated@example.com"
}
```

### Static Routes

#### 4. External API Route
- **Base Path**: `/external/**`
- **Target**: `https://api.external.com`
- **Purpose**: Proxy to external services

**Example Requests:**
```bash
# Proxy to external service
GET /external/api/v1/data

# POST to external service
POST /external/api/v1/submit
Content-Type: application/json

{
  "externalData": "value"
}
```

#### 5. Health Check Route
- **Base Path**: `/health/**`
- **Target**: `http://localhost:8080`
- **Purpose**: Health monitoring

**Example Requests:**
```bash
# Health check
GET /health/status

# Detailed health
GET /health/detailed
```

## 🛡️ Fallback Endpoints

### Generic Fallback
- **Endpoint**: `/fallback/{service-name}`
- **Method**: `GET`
- **Purpose**: Generic fallback for any service

**Example:**
```bash
GET /fallback/api-interceptor
```

**Response:**
```json
{
  "timestamp": "2024-01-15 10:30:00",
  "status": "SERVICE_UNAVAILABLE",
  "message": "Service api-interceptor is currently unavailable",
  "service": "api-interceptor",
  "fallback": true,
  "suggestion": "Please try again later or contact support"
}
```

### Service-Specific Fallbacks

#### API Interceptor Fallback
- **Endpoint**: `/fallback/api-interceptor`
- **Method**: `GET`

#### User Service Fallback
- **Endpoint**: `/fallback/user-service`
- **Method**: `GET`

#### Appointments Fallback
- **Endpoint**: `/fallback/appointments`
- **Method**: `GET`

## 📊 Monitoring Endpoints

### Actuator Endpoints

#### Health Check
- **Endpoint**: `/actuator/health`
- **Method**: `GET`
- **Purpose**: Application health status

**Response:**
```json
{
  "status": "UP",
  "components": {
    "circuitBreakers": {
      "status": "UP",
      "details": {
        "api-interceptor-circuit-breaker": {
          "status": "UP"
        },
        "appointments-circuit-breaker": {
          "status": "UP"
        },
        "user-service-circuit-breaker": {
          "status": "UP"
        }
      }
    },
    "discoveryComposite": {
      "status": "UP"
    },
    "gateway": {
      "status": "UP"
    }
  }
}
```

#### Gateway Information
- **Endpoint**: `/actuator/gateway`
- **Method**: `GET`
- **Purpose**: Gateway route information

**Response:**
```json
{
  "routes": [
    {
      "route_id": "api-interceptor-route",
      "route_definition": {
        "id": "api-interceptor-route",
        "predicates": [
          {
            "name": "Path",
            "args": {
              "pattern": "/api-interceptor/**"
            }
          }
        ],
        "filters": [
          {
            "name": "StripPrefix",
            "args": {
              "parts": 1
            }
          }
        ],
        "uri": "lb://API-INTERCEPTOR",
        "order": 0
      }
    }
  ]
}
```

#### Application Info
- **Endpoint**: `/actuator/info`
- **Method**: `GET`
- **Purpose**: Application information

**Response:**
```json
{
  "app": {
    "name": "API Gateway",
    "description": "Spring Cloud Gateway for Microservices Architecture",
    "version": "1.0.0",
    "environment": "development",
    "encoding": "UTF-8",
    "java": {
      "version": "17",
      "vendor": "Oracle Corporation"
    }
  },
  "build": {
    "artifact": "api-gateway",
    "name": "API Gateway",
    "version": "1.0.0"
  },
  "team": {
    "name": "Development Team",
    "contact": "dev@example.com"
  },
  "features": [
    "Service Discovery via Eureka",
    "Dynamic Routing with Load Balancing",
    "Circuit Breaker with Resilience4j",
    "Custom Request Logging",
    "Global CORS Support",
    "Health Monitoring",
    "Actuator Endpoints"
  ]
}
```

#### Metrics
- **Endpoint**: `/actuator/metrics`
- **Method**: `GET`
- **Purpose**: Available metrics

**Response:**
```json
{
  "names": [
    "gateway.requests",
    "gateway.requests.seconds",
    "gateway.requests.seconds.max",
    "gateway.requests.seconds.count",
    "gateway.requests.seconds.sum",
    "jvm.memory.used",
    "jvm.memory.committed",
    "jvm.memory.max"
  ]
}
```

## 🔧 Circuit Breaker Configuration

### Circuit Breaker States

1. **CLOSED**: Normal operation, requests pass through
2. **OPEN**: Circuit open, requests fail fast
3. **HALF_OPEN**: Limited requests allowed to test recovery

### Configuration Parameters

```yaml
resilience4j:
  circuitbreaker:
    instances:
      api-interceptor-circuit-breaker:
        sliding-window-size: 10          # Number of calls to monitor
        minimum-number-of-calls: 5       # Minimum calls before circuit opens
        failure-rate-threshold: 50       # Failure percentage threshold
        wait-duration-in-open-state: 10000  # Time in open state (ms)
```

### Circuit Breaker Metrics

Monitor circuit breaker status through:
- Actuator health endpoint
- Application logs
- Circuit breaker events

## 🌐 CORS Configuration

### Global CORS Settings

```yaml
globalcors:
  cors-configurations:
    '[/**]':
      allowed-origins: 
        - "http://localhost:3000"
        - "http://localhost:8080"
        - "http://localhost:4200"
        - "http://localhost:3001"
      allowed-methods: "*"
      allowed-headers: "*"
      max-age: 3600
```

### CORS Headers

- **Access-Control-Allow-Origin**: Configured origins
- **Access-Control-Allow-Methods**: All HTTP methods
- **Access-Control-Allow-Headers**: All headers
- **Access-Control-Max-Age**: 3600 seconds

## 📝 Request/Response Logging

### Request Logging Filter

All requests are logged with the following information:
- Timestamp
- HTTP method
- Request path
- Query parameters
- Headers
- Remote address
- Processing time
- Response status

### Log Format

```
=== Incoming Request ===
Timestamp: 2024-01-15 10:30:00.123
Method: GET
Path: /api-interceptor/health
Query: {}
Headers: {Accept=[*/*], User-Agent=[curl/7.68.0]}
Remote Address: /127.0.0.1:12345

=== Response ===
Status: 200 OK
Processing Time: 45ms
=== End Request ===
```

## 🚨 Error Handling

### HTTP Status Codes

- **200 OK**: Successful request
- **400 Bad Request**: Invalid request
- **404 Not Found**: Route not found
- **500 Internal Server Error**: Gateway error
- **503 Service Unavailable**: Service unavailable (circuit breaker open)

### Error Response Format

```json
{
  "timestamp": "2024-01-15 10:30:00",
  "status": "ERROR_TYPE",
  "message": "Detailed error message",
  "path": "/requested/path",
  "error": "Error description"
}
```

## 🔍 Testing Examples

### Using cURL

#### Test Service Discovery
```bash
# Test API Interceptor service
curl -X GET http://localhost:8080/api-interceptor/health

# Test User Service
curl -X GET http://localhost:8080/users/api/v1/users

# Test Appointments Service
curl -X POST http://localhost:8080/appointments/api/v1/appointments \
  -H "Content-Type: application/json" \
  -d '{"patientId": "123", "doctorId": "456", "dateTime": "2024-01-15T10:00:00Z"}'
```

#### Test Circuit Breaker
```bash
# Test fallback when service is down
curl -X GET http://localhost:8080/fallback/api-interceptor

# Test health endpoint
curl -X GET http://localhost:8080/actuator/health

# Test gateway routes
curl -X GET http://localhost:8080/actuator/gateway
```

### Using Postman

1. **Import Collection**: Create a new collection for API Gateway
2. **Base URL**: Set to `http://localhost:8080`
3. **Environment Variables**: Define service paths
4. **Test Scripts**: Add response validation

### Using JavaScript/Fetch

```javascript
// Test API Interceptor service
fetch('http://localhost:8080/api-interceptor/health')
  .then(response => response.json())
  .then(data => console.log(data))
  .catch(error => console.error('Error:', error));

// Test User Service with POST
fetch('http://localhost:8080/users/api/v1/users', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    username: 'test_user',
    email: 'test@example.com'
  })
})
.then(response => response.json())
.then(data => console.log(data));
```

## 📊 Performance Monitoring

### Key Metrics

- **Request Count**: Total requests processed
- **Response Time**: Average response time
- **Error Rate**: Percentage of failed requests
- **Circuit Breaker Status**: Open/Closed state
- **Service Health**: Individual service status

### Monitoring Tools

- **Spring Boot Actuator**: Built-in monitoring
- **Prometheus**: Metrics export
- **Grafana**: Visualization (if configured)
- **Application Logs**: Detailed request/response logging

## 🔐 Security Considerations

### CORS Security
- Origin restrictions prevent unauthorized access
- Method and header validation
- Credential handling configuration

### Request Validation
- Path-based routing validation
- Service discovery verification
- Error message sanitization

### Production Recommendations
- Enable HTTPS
- Implement authentication/authorization
- Add rate limiting
- Configure proper logging levels
- Monitor security events

## 📚 Additional Resources

- [Spring Cloud Gateway Reference](https://docs.spring.io/spring-cloud-gateway/docs/current/reference/html/)
- [Resilience4j Documentation](https://resilience4j.readme.io/)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [Netflix Eureka](https://github.com/Netflix/eureka/wiki)

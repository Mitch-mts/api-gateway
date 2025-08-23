# API Gateway - Quick Reference Guide

## 🚀 Quick Start Commands

### Build and Run
```bash
# Build the application
mvn clean package

# Run with Maven
mvn spring-boot:run

# Run with JAR
java -jar target/api-gateway-1.0.0.jar

# Run with profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Docker Commands
```bash
# Build image
docker build -t api-gateway:1.0.0 .

# Run container
docker run -d --name api-gateway -p 8080:8080 api-gateway:1.0.0

# View logs
docker logs -f api-gateway

# Stop container
docker stop api-gateway
```

## 📋 Configuration Quick Reference

### Essential Properties
```yaml
# Server Configuration
server:
  port: 8080

# Application Name
spring:
  application:
    name: api-gateway

# Eureka Configuration
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8762/eureka/

# Actuator Endpoints
management:
  endpoints:
    web:
      exposure:
        include: health,info,gateway,metrics
```

### Route Configuration Template
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: service-route
          uri: lb://SERVICE-NAME
          predicates:
            - Path=/service-path/**
          filters:
            - StripPrefix=1
            - CircuitBreaker=service-circuit-breaker
            - name: RequestLoggingFilter
```

### Circuit Breaker Configuration
```yaml
resilience4j:
  circuitbreaker:
    instances:
      service-circuit-breaker:
        sliding-window-size: 10
        minimum-number-of-calls: 5
        failure-rate-threshold: 50
        wait-duration-in-open-state: 10000
```

## 🔍 Health Check Commands

### Basic Health Checks
```bash
# Application health
curl http://localhost:8080/actuator/health

# Detailed health
curl http://localhost:8080/actuator/health?show-details=always

# Circuit breaker health
curl http://localhost:8080/actuator/health/circuitBreakers

# Discovery health
curl http://localhost:8080/actuator/health/discoveryComposite
```

### Service Status
```bash
# Application info
curl http://localhost:8080/actuator/info

# Gateway routes
curl http://localhost:8080/actuator/gateway

# Available metrics
curl http://localhost:8080/actuator/metrics
```

## 🛣️ Route Testing

### Test Service Routes
```bash
# API Interceptor
curl http://localhost:8080/api-interceptor/health

# Appointments
curl http://localhost:8080/appointments/api/v1/appointments

# User Service
curl http://localhost:8080/users/api/v1/users

# External API
curl http://localhost:8080/external/api/v1/data
```

### Test Fallbacks
```bash
# Generic fallback
curl http://localhost:8080/fallback/api-interceptor

# Service-specific fallback
curl http://localhost:8080/fallback/user-service
```

## 📊 Monitoring Commands

### Metrics Collection
```bash
# Gateway metrics
curl http://localhost:8080/actuator/metrics/gateway.requests

# JVM metrics
curl http://localhost:8080/actuator/metrics/jvm.memory.used

# Prometheus metrics
curl http://localhost:8080/actuator/prometheus
```

### Log Level Control
```bash
# Set log level at runtime
curl -X POST http://localhost:8080/actuator/loggers/com.example.apigateway \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel": "DEBUG"}'

# Reset log level
curl -X POST http://localhost:8080/actuator/loggers/com.example.apigateway \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel": null}'
```

## 🚨 Troubleshooting Commands

### Common Issues
```bash
# Check port usage
netstat -tulpn | grep :8080
lsof -i :8080

# Check Eureka connection
curl http://localhost:8762/eureka/apps

# Check JVM memory
jstat -gc <PID>

# Check application logs
tail -f logs/api-gateway.log
```

### Debug Information
```bash
# Enable debug logging
export LOGGING_LEVEL_COM_EXAMPLE_APIGATEWAY=DEBUG

# Check environment variables
env | grep SPRING
env | grep EUREKA

# Check Java version
java -version
```

## 🔧 Development Commands

### Maven Operations
```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package application
mvn clean package

# Install to local repository
mvn clean install

# Skip tests
mvn clean package -DskipTests
```

### Profile Management
```bash
# Run with dev profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Run with staging profile
mvn spring-boot:run -Dspring-boot.run.profiles=staging

# Run with prod profile
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## 🐳 Docker Operations

### Container Management
```bash
# List containers
docker ps -a

# Remove container
docker rm api-gateway

# Remove image
docker rmi api-gateway:1.0.0

# View container resources
docker stats api-gateway
```

### Docker Compose
```bash
# Start services
docker-compose up -d

# View logs
docker-compose logs -f api-gateway

# Scale service
docker-compose up -d --scale api-gateway=3

# Stop services
docker-compose down
```

## ☸️ Kubernetes Commands

### Basic Operations
```bash
# Apply resources
kubectl apply -f k8s/

# Check pods
kubectl get pods -n api-gateway

# Check services
kubectl get services -n api-gateway

# View logs
kubectl logs -f deployment/api-gateway -n api-gateway
```

### Deployment Management
```bash
# Update image
kubectl set image deployment/api-gateway api-gateway=api-gateway:1.0.1 -n api-gateway

# Check rollout status
kubectl rollout status deployment/api-gateway -n api-gateway

# Rollback deployment
kubectl rollout undo deployment/api-gateway -n api-gateway

# Scale deployment
kubectl scale deployment api-gateway --replicas=5 -n api-gateway
```

## 📝 Configuration Templates

### Environment-Specific Configs

#### Development
```yaml
# application-dev.yml
logging:
  level:
    com.example.apigateway: DEBUG
    org.springframework.cloud.gateway: DEBUG

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8762/eureka/
```

#### Production
```yaml
# application-prod.yml
logging:
  level:
    com.example.apigateway: WARN
    org.springframework.cloud.gateway: WARN

management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      show-details: never
```

### Custom Filter Configuration
```yaml
spring:
  cloud:
    gateway:
      default-filters:
        - name: RequestLoggingFilter
        - name: CircuitBreaker
          args:
            name: default-circuit-breaker
            fallbackUri: forward:/fallback/default
```

## 🔐 Security Configuration

### SSL/TLS Setup
```yaml
server:
  port: 8443
  ssl:
    key-store: classpath:keystore.p12
    key-store-password: ${KEYSTORE_PASSWORD}
    key-store-type: PKCS12
    key-alias: api-gateway
```

### CORS Configuration
```yaml
spring:
  cloud:
    gateway:
      globalcors:
        cors-configurations:
          '[/**]':
            allowed-origins: 
              - "http://localhost:3000"
              - "https://yourdomain.com"
            allowed-methods: "*"
            allowed-headers: "*"
            max-age: 3600
```

## 📊 Performance Tuning

### JVM Options
```bash
# Production JVM options
export JAVA_OPTS="
  -server
  -Xms2g
  -Xmx4g
  -XX:+UseG1GC
  -XX:MaxGCPauseMillis=200
  -Dspring.profiles.active=prod
"
```

### Gateway Performance
```yaml
spring:
  cloud:
    gateway:
      httpclient:
        pool:
          max-connections: 200
          max-idle-time: 15s
        connect-timeout: 5000
        response-timeout: 10s
```

## 🔄 Common Patterns

### Adding New Service Route
1. **Add route configuration** in `application.yml`
2. **Configure circuit breaker** in `resilience4j.circuitbreaker.instances`
3. **Add fallback method** in `FallbackController`
4. **Test the route** with curl commands

### Custom Filter Creation
1. **Extend** `AbstractGatewayFilterFactory`
2. **Implement** `apply` method
3. **Add** filter to route configuration
4. **Test** filter functionality

### Service Discovery Integration
1. **Ensure** Eureka server is running
2. **Verify** service registration
3. **Check** service health status
4. **Monitor** circuit breaker state

## 📚 Useful URLs

### Local Development
- **Gateway**: http://localhost:8080
- **Health**: http://localhost:8080/actuator/health
- **Info**: http://localhost:8080/actuator/info
- **Gateway Routes**: http://localhost:8080/actuator/gateway
- **Metrics**: http://localhost:8080/actuator/metrics

### External Services
- **Eureka Server**: http://localhost:8762/eureka/
- **API Interceptor**: http://localhost:8080/api-interceptor/**
- **Appointments**: http://localhost:8080/appointments/**
- **User Service**: http://localhost:8080/users/**
- **External API**: http://localhost:8080/external/**

## 🚨 Emergency Commands

### Quick Restart
```bash
# Stop application
pkill -f "api-gateway"

# Start application
mvn spring-boot:run

# Or with JAR
java -jar target/api-gateway-1.0.0.jar
```

### Reset Configuration
```bash
# Clear Maven cache
mvn clean

# Remove target directory
rm -rf target/

# Rebuild
mvn clean package
```

### Debug Mode
```bash
# Enable debug logging
export LOGGING_LEVEL_ROOT=DEBUG

# Run with debug profile
mvn spring-boot:run -Dspring-boot.run.profiles=debug
```

## 📋 Checklist

### Before Deployment
- [ ] All tests passing
- [ ] Configuration validated
- [ ] Environment variables set
- [ ] Dependencies available
- [ ] Port availability confirmed

### After Deployment
- [ ] Health check passes
- [ ] Routes accessible
- [ ] Circuit breakers functional
- [ ] Logs showing normal operation
- [ ] Metrics collection working

### Production Readiness
- [ ] SSL/TLS configured
- [ ] Security headers set
- [ ] Monitoring configured
- [ ] Backup procedures in place
- [ ] Rollback plan ready

# API Gateway - Deployment Guide

## Overview

This guide provides comprehensive instructions for deploying the Spring Cloud Gateway application in various environments, from local development to production deployment.

## 🏗️ Prerequisites

### System Requirements
- **Java**: Version 17 or higher
- **Memory**: Minimum 512MB RAM, recommended 1GB+
- **Disk**: Minimum 100MB free space
- **Network**: Access to Eureka server and target services

### Software Dependencies
- **Maven**: Version 3.6 or higher
- **Docker**: Version 20.10+ (for containerized deployment)
- **Kubernetes**: Version 1.20+ (for K8s deployment)

## 🚀 Local Development Deployment

### 1. Environment Setup

#### Install Java 17
```bash
# macOS (using Homebrew)
brew install openjdk@17

# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-17-jdk

# CentOS/RHEL
sudo yum install java-17-openjdk-devel

# Verify installation
java -version
```

#### Install Maven
```bash
# macOS
brew install maven

# Ubuntu/Debian
sudo apt install maven

# Verify installation
mvn -version
```

### 2. Build and Run

#### Clone and Build
```bash
# Navigate to project directory
cd api-gateway

# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package application
mvn clean package
```

#### Start Application
```bash
# Option 1: Using Maven
mvn spring-boot:run

# Option 2: Using JAR file
java -jar target/api-gateway-1.0.0.jar

# Option 3: With custom profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 3. Verify Deployment

#### Check Application Status
```bash
# Health check
curl http://localhost:8080/actuator/health

# Application info
curl http://localhost:8080/actuator/info

# Gateway routes
curl http://localhost:8080/actuator/gateway
```

#### Test Service Routing
```bash
# Test API Interceptor route
curl http://localhost:8080/api-interceptor/health

# Test fallback
curl http://localhost:8080/fallback/api-interceptor
```

## 🐳 Docker Deployment

### 1. Create Dockerfile

```dockerfile
# Use OpenJDK 17 slim image
FROM openjdk:17-jdk-slim

# Set working directory
WORKDIR /app

# Copy JAR file
COPY target/api-gateway-1.0.0.jar app.jar

# Expose port
EXPOSE 8080

# Set JVM options
ENV JAVA_OPTS="-Xmx512m -Xms256m"

# Run application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### 2. Build Docker Image

```bash
# Build image
docker build -t api-gateway:1.0.0 .

# Tag for registry (optional)
docker tag api-gateway:1.0.0 your-registry/api-gateway:1.0.0

# Push to registry (optional)
docker push your-registry/api-gateway:1.0.0
```

### 3. Run Container

#### Basic Run
```bash
# Run with default configuration
docker run -d \
  --name api-gateway \
  -p 8080:8080 \
  api-gateway:1.0.0
```

#### With Environment Variables
```bash
# Run with custom configuration
docker run -d \
  --name api-gateway \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=docker \
  -e EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=http://host.docker.internal:8762/eureka/ \
  -e SERVER_PORT=8080 \
  api-gateway:1.0.0
```

#### With Volume Mounts
```bash
# Run with external configuration
docker run -d \
  --name api-gateway \
  -p 8080:8080 \
  -v $(pwd)/config:/app/config \
  -e SPRING_CONFIG_LOCATION=file:/app/config/ \
  api-gateway:1.0.0
```

### 4. Docker Compose

#### docker-compose.yml
```yaml
version: '3.8'

services:
  api-gateway:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=http://eureka:8762/eureka/
    depends_on:
      - eureka
    networks:
      - microservices

  eureka:
    image: springcloud/eureka
    ports:
      - "8762:8761"
    environment:
      - SERVER_PORT=8761
    networks:
      - microservices

networks:
  microservices:
    driver: bridge
```

#### Run with Docker Compose
```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f api-gateway

# Stop services
docker-compose down
```

## ☸️ Kubernetes Deployment

### 1. Create Namespace

```yaml
# namespace.yaml
apiVersion: v1
kind: Namespace
metadata:
  name: api-gateway
  labels:
    name: api-gateway
```

### 2. Create ConfigMap

```yaml
# configmap.yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: api-gateway-config
  namespace: api-gateway
data:
  application.yml: |
    server:
      port: 8080
    
    spring:
      application:
        name: api-gateway
      
      cloud:
        gateway:
          discovery:
            locator:
              enabled: true
              lower-case-service-id: true
          
          routes:
            - id: api-interceptor-route
              uri: lb://API-INTERCEPTOR
              predicates:
                - Path=/api-interceptor/**
              filters:
                - StripPrefix=1
                - CircuitBreaker=api-interceptor-circuit-breaker
                - name: RequestLoggingFilter
    
    eureka:
      client:
        service-url:
          defaultZone: http://eureka-service:8761/eureka/
```

### 3. Create Deployment

```yaml
# deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: api-gateway
  namespace: api-gateway
  labels:
    app: api-gateway
spec:
  replicas: 3
  selector:
    matchLabels:
      app: api-gateway
  template:
    metadata:
      labels:
        app: api-gateway
    spec:
      containers:
      - name: api-gateway
        image: api-gateway:1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "kubernetes"
        - name: SERVER_PORT
          value: "8080"
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 60
          periodSeconds: 30
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        volumeMounts:
        - name: config
          mountPath: /app/config
      volumes:
      - name: config
        configMap:
          name: api-gateway-config
```

### 4. Create Service

```yaml
# service.yaml
apiVersion: v1
kind: Service
metadata:
  name: api-gateway-service
  namespace: api-gateway
  labels:
    app: api-gateway
spec:
  type: LoadBalancer
  ports:
  - port: 80
    targetPort: 8080
    protocol: TCP
  selector:
    app: api-gateway
```

### 5. Create Ingress (Optional)

```yaml
# ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: api-gateway-ingress
  namespace: api-gateway
  annotations:
    nginx.ingress.kubernetes.io/rewrite-target: /
    nginx.ingress.kubernetes.io/ssl-redirect: "true"
spec:
  rules:
  - host: api.example.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: api-gateway-service
            port:
              number: 80
  tls:
  - hosts:
    - api.example.com
    secretName: api-gateway-tls
```

### 6. Deploy to Kubernetes

```bash
# Apply all resources
kubectl apply -f namespace.yaml
kubectl apply -f configmap.yaml
kubectl apply -f deployment.yaml
kubectl apply -f service.yaml
kubectl apply -f ingress.yaml

# Check deployment status
kubectl get pods -n api-gateway
kubectl get services -n api-gateway
kubectl get ingress -n api-gateway

# View logs
kubectl logs -f deployment/api-gateway -n api-gateway
```

## 🌍 Environment-Specific Configurations

### Development Environment

#### application-dev.yml
```yaml
server:
  port: 8080

spring:
  application:
    name: api-gateway
  
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8762/eureka/
  instance:
    prefer-ip-address: true

logging:
  level:
    com.example.apigateway: DEBUG
    org.springframework.cloud.gateway: DEBUG
```

### Staging Environment

#### application-staging.yml
```yaml
server:
  port: 8080

spring:
  application:
    name: api-gateway
  
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true

eureka:
  client:
    service-url:
      defaultZone: http://staging-eureka:8761/eureka/
  instance:
    prefer-ip-address: true

logging:
  level:
    com.example.apigateway: INFO
    org.springframework.cloud.gateway: INFO

management:
  endpoints:
    web:
      exposure:
        include: health,info,gateway
```

### Production Environment

#### application-prod.yml
```yaml
server:
  port: 8080

spring:
  application:
    name: api-gateway
  
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true

eureka:
  client:
    service-url:
      defaultZone: http://prod-eureka:8761/eureka/
  instance:
    prefer-ip-address: true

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

resilience4j:
  circuitbreaker:
    instances:
      api-interceptor-circuit-breaker:
        sliding-window-size: 20
        minimum-number-of-calls: 10
        failure-rate-threshold: 30
        wait-duration-in-open-state: 30000
```

## 📊 Monitoring and Health Checks

### Health Check Endpoints

```bash
# Basic health check
curl http://localhost:8080/actuator/health

# Detailed health check
curl http://localhost:8080/actuator/health?show-details=always

# Specific component health
curl http://localhost:8080/actuator/health/circuitBreakers
curl http://localhost:8080/actuator/health/discoveryComposite
```

### Metrics Collection

#### Prometheus Configuration
```yaml
# prometheus.yml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'api-gateway'
    static_configs:
      - targets: ['api-gateway:8080']
    metrics_path: '/actuator/prometheus'
    scrape_interval: 5s
```

#### Grafana Dashboard
```json
{
  "dashboard": {
    "title": "API Gateway Dashboard",
    "panels": [
      {
        "title": "Request Rate",
        "type": "graph",
        "targets": [
          {
            "expr": "rate(gateway_requests_total[5m])",
            "legendFormat": "{{route}}"
          }
        ]
      },
      {
        "title": "Response Time",
        "type": "graph",
        "targets": [
          {
            "expr": "histogram_quantile(0.95, rate(gateway_requests_seconds_bucket[5m]))",
            "legendFormat": "95th percentile"
          }
        ]
      }
    ]
  }
}
```

## 🔐 Security Configuration

### SSL/TLS Configuration

#### application-ssl.yml
```yaml
server:
  port: 8443
  ssl:
    key-store: classpath:keystore.p12
    key-store-password: ${KEYSTORE_PASSWORD}
    key-store-type: PKCS12
    key-alias: api-gateway
    enabled: true

spring:
  cloud:
    gateway:
      httpclient:
        ssl:
          useInsecureTrustManager: false
          trustedX509Certificates: classpath:truststore.p12
```

#### Generate SSL Certificates
```bash
# Generate keystore
keytool -genkeypair \
  -alias api-gateway \
  -keyalg RSA \
  -keysize 2048 \
  -storetype PKCS12 \
  -keystore keystore.p12 \
  -validity 365

# Generate truststore
keytool -import \
  -alias trusted-ca \
  -file ca-cert.pem \
  -keystore truststore.p12 \
  -storetype PKCS12
```

### Authentication and Authorization

#### Security Configuration
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://auth-server.com
          jwk-set-uri: https://auth-server.com/.well-known/jwks.json

  cloud:
    gateway:
      default-filters:
        - name: OAuth2ResourceServer
```

## 🚨 Troubleshooting

### Common Deployment Issues

#### 1. Port Already in Use
```bash
# Check port usage
netstat -tulpn | grep :8080
lsof -i :8080

# Kill process using port
kill -9 <PID>
```

#### 2. Eureka Connection Failed
```bash
# Check Eureka server status
curl http://eureka-server:8761/eureka/apps

# Verify network connectivity
telnet eureka-server 8761
```

#### 3. Memory Issues
```bash
# Check JVM memory usage
jstat -gc <PID>

# Adjust JVM options
export JAVA_OPTS="-Xmx1g -Xms512m -XX:+UseG1GC"
```

#### 4. Circuit Breaker Not Working
```bash
# Check circuit breaker status
curl http://localhost:8080/actuator/health/circuitBreakers

# Verify configuration
grep -A 10 "resilience4j" application.yml
```

### Log Analysis

#### Enable Debug Logging
```yaml
logging:
  level:
    root: INFO
    com.example.apigateway: DEBUG
    org.springframework.cloud.gateway: DEBUG
    reactor.netty: DEBUG
```

#### Log File Configuration
```yaml
logging:
  file:
    name: logs/api-gateway.log
  logback:
    rollingpolicy:
      max-file-size: 10MB
      max-history: 30
```

## 📈 Performance Tuning

### JVM Optimization

#### Production JVM Options
```bash
export JAVA_OPTS="
  -server
  -Xms2g
  -Xmx4g
  -XX:+UseG1GC
  -XX:MaxGCPauseMillis=200
  -XX:+UseStringDeduplication
  -XX:+OptimizeStringConcat
  -Djava.net.preferIPv4Stack=true
  -Dspring.profiles.active=prod
"
```

#### Memory Configuration
```yaml
# application-prod.yml
spring:
  jvm:
    memory:
      initial: 2g
      maximum: 4g
      new-generation: 1g
```

### Gateway Performance

#### Connection Pooling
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

#### Circuit Breaker Tuning
```yaml
resilience4j:
  circuitbreaker:
    instances:
      default:
        sliding-window-size: 50
        minimum-number-of-calls: 20
        failure-rate-threshold: 25
        wait-duration-in-open-state: 60000
        permitted-number-of-calls-in-half-open-state: 10
```

## 🔄 Rolling Updates

### Blue-Green Deployment

#### Update Strategy
```yaml
# deployment.yaml
spec:
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxSurge: 1
      maxUnavailable: 0
  replicas: 3
```

#### Deployment Commands
```bash
# Update image
kubectl set image deployment/api-gateway api-gateway=api-gateway:1.0.1 -n api-gateway

# Monitor rollout
kubectl rollout status deployment/api-gateway -n api-gateway

# Rollback if needed
kubectl rollout undo deployment/api-gateway -n api-gateway
```

## 📚 Additional Resources

- [Spring Boot Deployment Guide](https://docs.spring.io/spring-boot/docs/current/reference/html/deployment.html)
- [Docker Best Practices](https://docs.docker.com/develop/dev-best-practices/)
- [Kubernetes Deployment Strategies](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/)
- [Spring Cloud Gateway Reference](https://docs.spring.io/spring-cloud-gateway/docs/current/reference/html/)

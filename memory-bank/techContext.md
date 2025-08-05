# Trading AI Technical Context

## Technology Stack
- **Language**: Java 17
- **Framework**: Spring Boot 3.1.0
- **AI Framework**: Spring AI (planned integration)
- **Build Tool**: Maven
- **Containerization**: Docker
- **Monitoring**: Prometheus + Grafana
- **Testing**: JUnit 5, Mockito

## Development Environment
- **IDE**: VS Code with Java extensions
- **Build**: Maven wrapper
- **Version Control**: Git
- **Package Management**: Maven Central

## Key Dependencies
```xml
<dependencies>
    <!-- Spring Boot Starters -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    
    <!-- Prometheus metrics -->
    <dependency>
        <groupId>io.micrometer</groupId>
        <artifactId>micrometer-registry-prometheus</artifactId>
    </dependency>
    
    <!-- Testing -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## Project Structure
```
src/main/java/com/arbitrage/
├── agents/           # Agent implementations
├── config/           # Configuration classes
├── models/           # Data models
├── services/         # Exchange services
├── utils/            # Utility classes
└── TradingAiApplication.java

src/main/resources/
├── application.properties
└── logback-spring.xml

src/test/java/com/arbitrage/
├── agents/           # Agent tests
├── services/         # Service tests
├── mocks/            # Mock implementations
├── integration/      # Integration tests
├── performance/      # Performance tests
└── utils/            # Utility tests
```

## Configuration Files
- **application.properties**: Main configuration
- **.env**: Environment variables
- **Dockerfile**: Container definition
- **docker-compose.yml**: Service orchestration
- **prometheus.yml**: Monitoring configuration

## Build and Deployment
- **Local Build**: `mvn clean package`
- **Docker Build**: `docker-compose build`
- **Run**: `docker-compose up -d`
- **Testing**: `mvn test`

## Development Patterns
- **Dependency Injection**: Spring @Autowired
- **Configuration**: @ConfigurationProperties
- **Testing**: @Mock, @InjectMocks, @Test
- **Logging**: SLF4J with Logback
- **REST APIs**: @RestController, @RequestMapping

## Code Quality
- **Code Style**: Google Java Style Guide
- **Static Analysis**: SonarQube integration planned
- **Code Coverage**: Target > 80%
- **Documentation**: Javadoc for all public methods

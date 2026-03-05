# Claims Metrics Service - Database Migration & Testing Guide

## Overview
This document details the migration from H2 to MySQL, the introduction of testing infrastructure, and industry-standard best practices implemented in the Claims Metrics Service.

## Changes Made

### 1. Database Configuration Changes

#### Development Profile (application.yml)
- **Database**: MySQL 8.0+
- **Connection String**: `jdbc:mysql://localhost:3306/claiminsight_metrics`
- **Driver**: `com.mysql.cj.jdbc.Driver`
- **Dialect**: `org.hibernate.dialect.MySQLDialect`
- **DDL Strategy**: `validate` (ensures schema exists but doesn't auto-create)
- **Connection Pooling**: HikariCP with max pool size of 10
- **Environment Variables**: 
  - `MYSQL_USER` (default: root)
  - `MYSQL_PASSWORD` (default: password)

**Usage**: 
```bash
# For development environment
mvn clean test -P default
# or
mvn spring-boot:run
```

#### Test Profile (application-test.yml)
- **Database**: H2 In-Memory
- **Connection String**: `jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MySQL`
- **Driver**: `org.h2.Driver`
- **Dialect**: `org.hibernate.dialect.H2Dialect`
- **DDL Strategy**: `create-drop` (creates schema for each test, drops after)
- **H2 Console**: Disabled in tests

**Usage**:
```bash
# Runs with test profile automatically
mvn clean test
```

### 2. Maven Dependency Changes

#### Removed:
- PostgreSQL Driver (postgresql)
- H2 Database with runtime scope

#### Added:
- MySQL Connector Java (mysql-connector-j) - runtime scope
- H2 Database (h2) - test scope only
- TestContainers (1.19.3) - for advanced integration testing
  - testcontainers
  - mysql-testcontainers
  - junit-jupiter-testcontainers

#### Updated:
- Maven Compiler Plugin: Java 8 → Java 17 (matches project version)

### 3. Java/Architecture Best Practices Implemented

#### Service Layer Design
- **Interface Abstraction**: `ClaimKPIService` interface with `ClaimKPIServiceImpl` implementation
- **Separation of Concerns**: Clear boundaries between service, repository, and controller layers
- **Dependency Injection**: Constructor-based DI using Lombok's `@RequiredArgsConstructor`
- **Transaction Management**: Implicit via Spring `@Service` and JPA operations

#### Naming Conventions (Applied)
- **Entities**: Singular, PascalCase (e.g., `ClaimKPI`)
- **DTOs**: Clear naming with Request/Response suffixes
  - Request: `ClaimKPIRequest`, `ComputeKPIRequest`
  - Response: `ClaimKPIResponse`, `KPISummaryResponse`
- **Services**: Suffix with `Service` (interface) and `ServiceImpl` (implementation)
- **Controllers**: Suffix with `Controller` using REST conventions
- **Repositories**: Suffix with `Repository` extending `JpaRepository`
- **Tables**: snake_case (e.g., `claim_kpi`)
- **Columns**: snake_case with nullable defaults explicitly set

#### API Response Wrapper
- **Standard Format**: Generic `ApiResponse<T>` wrapper for all responses
- **HTTP Status Codes**:
  - 201: Created (POST)
  - 200: OK (GET, PUT)
  - 204: No Content (DELETE)
  - 400: Bad Request (validation errors)
  - 404: Not Found (resource not found)
  - 500: Internal Server Error (exception handling)

#### Entity JPA Annotations
- **Proper Auditing**: `@PrePersist` and `@PreUpdate` for timestamp tracking
- **Column Constraints**: Nullable, precision, scale defined
- **Enum Handling**: `@Enumerated(EnumType.STRING)` for metric names
- **Decimal Precision**: `@Column(precision=18, scale=4)` for BigDecimal values

#### Exception Handling
- **Custom Exceptions**: `ResourceNotFoundException` with meaningful messages
- **Global Exception Handler**: `GlobalExceptionHandler` for centralized error handling
- **Validation**: JSR-380 annotations in DTOs

---

## Testing Infrastructure

### Test Architecture
Three-tier testing strategy following industry standards:

```
┌─────────────────────────────────────────────┐
│ Unit Tests (ClaimKPIServiceImplTest)        │
│ - Mocked repository dependencies            │
│ - Fast execution                            │
│ - Isolated business logic testing           │
└─────────────────────────────────────────────┘
                     ↓
┌─────────────────────────────────────────────┐
│ Integration Tests                           │
│ - H2 In-Memory Database                     │
│ - ClaimKPIServiceImplIntegrationTest        │
│ - ClaimKPIRepositoryTest                    │
│ - Full persistence layer testing            │
└─────────────────────────────────────────────┘
                     ↓
┌─────────────────────────────────────────────┐
│ Controller Tests (ClaimKPIControllerTest)   │
│ - MockMvc for REST endpoint testing         │
│ - HTTP status code verification            │
│ - Response format validation                │
└─────────────────────────────────────────────┘
```

### Test Classes Created

#### 1. **ClaimKPIServiceImplTest.java** (Unit Tests)
- **Purpose**: Test service business logic with mocked repository
- **Test Count**: 25+ test cases
- **Coverage**:
  - CRUD operations (Create, Read, Update, Delete)
  - Query methods (by claim, metric, date range, LOB, region)
  - Aggregation functions (summary calculations)
  - KPI computation logic
  - Error handling and validation
- **Key Annotations**:
  - `@ExtendWith(MockitoExtension.class)` - Mockito integration
  - `@Mock` - Mocked repository
  - `@InjectMocks` - Service under test
  - `@BeforeEach` - Test setup with sample data

#### 2. **ClaimKPIServiceImplIntegrationTest.java** (Integration Tests)
- **Purpose**: Test service with actual H2 database persistence
- **Test Count**: 15+ test cases
- **Coverage**:
  - Complete CRUD operations with database
  - Query method validation against real data
  - Date range queries
  - Multi-record operations
  - Data consistency checks
  - KPI computation and aggregation with database
- **Key Annotations**:
  - `@DataJpaTest` - Loads only JPA/database configuration
  - `@Import(ClaimKPIServiceImpl.class)` - Includes service in test context
  - `@ActiveProfiles("test")` - Uses H2 test profile
  - `@BeforeEach` - Cleans database before each test

#### 3. **ClaimKPIRepositoryTest.java** (Repository Tests)
- **Purpose**: Test JPA query methods and repository layer
- **Test Count**: 20+ test cases
- **Coverage**:
  - CRUD operations via repository
  - Custom query methods
  - Filtering by various criteria
  - Aggregation queries (averages, min/max)
  - Ordering and sorting
  - Edge cases (empty results, not found)
- **Key Testing**:
  - `findByClaimId()` - Multi-record retrieval
  - `findByMetricName()` - Enum-based queries
  - `findByMetricDateBetween()` - Range queries
  - `findAverageByMetricAndDateRange()` - Aggregation
  - `findByClaimIdAndMetricName()` - Combined filters

#### 4. **ClaimKPIControllerTest.java** (Controller Tests)
- **Purpose**: Test REST endpoints and HTTP behavior
- **Test Count**: 15+ test cases
- **Coverage**:
  - POST /api/kpi - Create KPI (201 Created)
  - GET /api/kpi - Get all KPIs (200 OK)
  - GET /api/kpi/{id} - Get by ID (200 OK / 404 Not Found)
  - GET /api/kpi/by-claim/{claimId} - Query by claim
  - GET /api/kpi/by-metric/{metric} - Query by metric
  - GET /api/kpi/by-lob/{lob} - Query by line of business
  - GET /api/kpi/by-region/{region} - Query by region
  - PUT /api/kpi/{id} - Update KPI (200 OK / 404 Not Found)
  - DELETE /api/kpi/{id} - Delete KPI (204 No Content / 404 Not Found)
  - Swagger endpoints validation
- **Key Annotations**:
  - `@SpringBootTest` - Full application context
  - `@AutoConfigureMockMvc` - MockMvc configuration
  - `@MockBean` - Mocked service layer
  - `perform()` - HTTP request execution
  - `jsonPath()` - Response validation

### Running Tests

#### Run All Tests
```bash
mvn clean test
```

#### Run Specific Test Class
```bash
mvn clean test -Dtest=ClaimKPIServiceImplTest
mvn clean test -Dtest=ClaimKPIServiceImplIntegrationTest
mvn clean test -Dtest=ClaimKPIRepositoryTest
mvn clean test -Dtest=ClaimKPIControllerTest
```

#### Run with Coverage Report
```bash
mvn clean test jacoco:report
# Coverage report: target/site/jacoco/index.html
```

#### Run Tests in IDE
- **IntelliJ IDEA**: Right-click test class → Run 'ClassName'
- **VS Code**: Click "Run Test" above test class
- **Eclipse**: Right-click → Run As → JUnit Test

---

## Database Schema

### MySQL Setup Instructions

#### 1. Create Database
```sql
CREATE DATABASE claiminsight_metrics CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE claiminsight_metrics;
```

#### 2. Spring Boot will create tables via Hibernate
Set `spring.jpa.hibernate.ddl-auto=create` for initial setup, then change to `validate`

#### 3. Or manually create schema (Optional)
```sql
CREATE TABLE claim_kpi (
    kpi_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    claim_id VARCHAR(50) NOT NULL,
    metric_name VARCHAR(50) NOT NULL,
    metric_value DECIMAL(18, 4) NOT NULL,
    metric_date DATE NOT NULL,
    unit VARCHAR(50),
    notes VARCHAR(500),
    line_of_business VARCHAR(50),
    region VARCHAR(50),
    claim_type VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_claim_id (claim_id),
    INDEX idx_metric_name (metric_name),
    INDEX idx_metric_date (metric_date),
    INDEX idx_lob (line_of_business),
    INDEX idx_region (region),
    UNIQUE INDEX idx_claim_metric_date (claim_id, metric_name, metric_date)
);
```

### Database Configuration
- **Environment Variables**:
  ```bash
  export MYSQL_USER=root
  export MYSQL_PASSWORD=your_password
  ```
  Or set in IDE configurations/Docker.

---

## Performance Profiling & Testing

### Profile Activation
- **Development**: Default (uses MySQL)
  ```bash
  mvn spring-boot:run
  ```
- **Testing**: Automatic with H2
  ```bash
  mvn clean test
  ```

### Performance Testing Recommendations

#### 1. Load Testing (JMeter/Gatling)
```bash
# Example: Test KPI retrieval under load
jmeter -n -t tests/load-test.jmx -l results.jtl -j logs.jtl
```

#### 2. Query Performance Analysis
- Enable query logging in `application.yml`:
  ```yaml
  logging:
    level:
      org.hibernate.SQL: DEBUG
      org.hibernate.type.descriptor.sql.BasicBinder: TRACE
  ```

#### 3. Database Profiling
- Use MySQL Workbench for query execution plans
- Analyze slow query log:
  ```sql
  SET GLOBAL slow_query_log = 'ON';
  SET GLOBAL long_query_time = 0.5;
  ```

---

## Code Quality & Standards

### Applied Best Practices

#### 1. **Lombok Integration**
- Reduces boilerplate with `@Getter`, `@Setter`, `@Builder`, `@RequiredArgsConstructor`
- Maintains code readability while reducing lines of code

#### 2. **Validation**
- JSR-380 annotations on DTOs (`@NotNull`, `@NotBlank`)
- Global exception handler for consistent error responses

#### 3. **OpenAPI/Swagger**
- Integrated with Spring Doc OpenAPI
- Auto-generates API documentation
- Available at: `/swagger-ui.html`

#### 4. **Logging**
- Structured logging at appropriate levels
- DEBUG for business operations
- TRACE for SQL binding parameters

#### 5. **Testing Best Practices**
- **AAA Pattern**: Arrange, Act, Assert
- **Clear Test Names**: Describe what is being tested and expected result
- **Test Data Builders**: Reusable test object creation
- **Isolation**: Each test independent of others
- **Cleanup**: `@BeforeEach` and teardown ensure clean state

---

## Migration Checklist

- [x] Update pom.xml with MySQL driver and test dependencies
- [x] Create application.yml for MySQL (dev profile)
- [x] Create application-test.yml for H2 (test profile)
- [x] Implement ClaimKPIServiceImplTest (unit tests)
- [x] Implement ClaimKPIServiceImplIntegrationTest (integration tests)
- [x] Implement ClaimKPIRepositoryTest (repository tests)
- [x] Implement ClaimKPIControllerTest (controller tests)
- [x] Update Maven compiler to Java 17
- [ ] Setup MySQL database and user credentials
- [ ] Run `mvn clean test` to verify all tests pass
- [ ] Run `mvn clean package` to create production build
- [ ] Deploy to development environment

---

## Troubleshooting

### Test Failures

#### H2 Compatibility Issues
- **Problem**: H2 syntax different from MySQL
- **Solution**: Use `MODE=MySQL` in H2 connection string to enable MySQL compatibility mode

#### Database Connection Issues
- **Problem**: MySQL connection refused
- **Solution**: Ensure MySQL is running and credentials are correct
  ```bash
  mysql -u root -p -h localhost
  ```

#### Missing Test Data
- **Problem**: Tests fail due to empty database
- **Solution**: All integration tests use `@BeforeEach` to clean up before each test

#### Slow Tests
- **Problem**: Integration tests running slow
- **Solution**: 
  - Use H2 in-memory for unit tests (already done)
  - Use TestContainers for MySQL integration tests (optional, for MySQL-specific tests)
  - Reduce test data volume

---

## Future Enhancements

1. **Performance Testing**: Add JMeter/Gatling load testing suite
2. **Mutation Testing**: Integrate PIT (Pitest) for comprehensive coverage
3. **Contract Testing**: Add Consumer Driven Contract tests for API consumers
4. **Chaos Engineering**: Add test scenarios for failure handling
5. **E2E Testing**: Add Selenium/Playwright tests for UI (if applicable)
6. **CI/CD Integration**: GitLab CI/GitHub Actions pipeline integration

---

## References

- [Spring Boot Testing Guide](https://spring.io/guides/gs/testing-web/)
- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [TestContainers Documentation](https://www.testcontainers.org/)
- [Spring Data JPA Testing](https://spring.io/guides/gs/accessing-data-jpa/)
- [MySQL Connector/J Documentation](https://dev.mysql.com/doc/connector-j/8.0/en/)
- [H2 Database Documentation](https://www.h2database.com/)

---

**Last Updated**: 2026-03-05
**Version**: 1.0.0


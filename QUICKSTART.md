# Quick Start Guide - Claims Metrics Service

## 🚀 5-Minute Quick Start

### Step 1: Prerequisites
```bash
✓ Java 17+ installed
✓ Maven 3.8.0+ installed  
✓ MySQL 8.0+ installed
✓ IDE (IntelliJ IDEA, VS Code, or Eclipse)
```

### Step 2: Setup MySQL Database
```bash
# Option A: Using provided SQL script
mysql -u root -p < DATABASE_SETUP.sql

# Option B: Manual setup
mysql -u root -p
> CREATE DATABASE claiminsight_metrics;
> USE claiminsight_metrics;
> exit
```

### Step 3: Configure Environment (Optional)
```bash
# Set MySQL credentials (defaults: root/password)
export MYSQL_USER=root
export MYSQL_PASSWORD=password
```

### Step 4: Run Tests
```bash
cd claims-metrics-service
mvn clean test
```

### Step 5: Start Application
```bash
mvn spring-boot:run
```

Application will start at: **http://localhost:8083**

### Step 6: Access Swagger API Documentation
```
http://localhost:8083/swagger-ui.html
```

---

## 📂 Project Structure

```
claims-metrics-service/
├── src/
│   ├── main/
│   │   ├── java/com/claiminsight/metrics/
│   │   │   ├── ClaimsMetricsServiceApplication.java
│   │   │   ├── config/                      ← Configuration
│   │   │   │   └── SwaggerConfig.java
│   │   │   ├── controller/                  ← REST API
│   │   │   │   └── ClaimKPIController.java
│   │   │   ├── service/                     ← Business Logic
│   │   │   │   ├── ClaimKPIService.java
│   │   │   │   └── impl/
│   │   │   │       └── ClaimKPIServiceImpl.java
│   │   │   ├── repository/                  ← Data Access
│   │   │   │   └── ClaimKPIRepository.java
│   │   │   ├── entity/                      ← JPA Entities
│   │   │   │   └── ClaimKPI.java
│   │   │   ├── dto/                         ← Data Transfer Objects
│   │   │   │   ├── request/
│   │   │   │   │   ├── ClaimKPIRequest.java
│   │   │   │   │   └── ComputeKPIRequest.java
│   │   │   │   └── response/
│   │   │   │       ├── ApiResponse.java
│   │   │   │       ├── ClaimKPIResponse.java
│   │   │   │       └── KPISummaryResponse.java
│   │   │   └── exception/                   ← Error Handling
│   │   │       ├── GlobalExceptionHandler.java
│   │   │       └── ResourceNotFoundException.java
│   │   └── resources/
│   │       ├── application.yml              ← MySQL Config (Dev)
│   │       └── application-test.yml         ← H2 Config (Test)
│   └── test/
│       └── java/com/claiminsight/metrics/
│           ├── service/impl/
│           │   ├── ClaimKPIServiceImplTest.java              (Unit - 25+ tests)
│           │   └── ClaimKPIServiceImplIntegrationTest.java   (Integration - 15+ tests)
│           ├── repository/
│           │   └── ClaimKPIRepositoryTest.java              (Repository - 20+ tests)
│           └── controller/
│               └── ClaimKPIControllerTest.java              (Controller - 15+ tests)
├── pom.xml
├── README.md
├── QUICKSTART.md                   ← This file
├── PROJECT_STRUCTURE.md            ← Detailed layer architecture
├── MIGRATION_AND_TESTING_GUIDE.md
└── DATABASE_SETUP.sql
```

**Note**: Project structure has been cleaned and follows industry-standard layered architecture.
For detailed information about each layer, see [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md)

---

## 🧪 Running Tests

### All Tests
```bash
mvn clean test
```

### Unit Tests Only
```bash
mvn clean test -Dtest=ClaimKPIServiceImplTest
```

### Integration Tests
```bash
mvn clean test -Dtest=ClaimKPIServiceImplIntegrationTest
```

### Repository Tests
```bash
mvn clean test -Dtest=ClaimKPIRepositoryTest
```

### Controller Tests
```bash
mvn clean test -Dtest=ClaimKPIControllerTest
```

### Test Coverage Report
```bash
mvn clean test jacoco:report
# View: target/site/jacoco/index.html
```

---

## 🔗 API Endpoints

### Create KPI
```bash
POST /api/kpi
Content-Type: application/json

{
  "claimId": "CLM-2024-001",
  "metricName": "TAT",
  "metricValue": 12.50,
  "metricDate": "2024-01-15",
  "unit": "days",
  "lineOfBusiness": "AUTO",
  "region": "NORTH_EAST",
  "claimType": "COLLISION"
}
```

### Get All KPIs
```bash
GET /api/kpi
```

### Get KPI by ID
```bash
GET /api/kpi/{kpiId}
```

### Get KPIs by Claim
```bash
GET /api/kpi/by-claim/{claimId}
```

### Get KPIs by Metric
```bash
GET /api/kpi/by-metric/{metricName}
```

### Get KPIs by Line of Business
```bash
GET /api/kpi/by-lob/{lob}
```

### Get KPIs by Region
```bash
GET /api/kpi/by-region/{region}
```

### Get KPIs by Date Range
```bash
GET /api/kpi/by-date-range?from=2024-01-01&to=2024-01-31
```

### Update KPI
```bash
PUT /api/kpi/{kpiId}
Content-Type: application/json

{ /* updated KPI data */ }
```

### Delete KPI
```bash
DELETE /api/kpi/{kpiId}
```

### Compute & Save KPIs
```bash
POST /api/kpi/compute
Content-Type: application/json

{
  "claimId": "CLM-2024-002",
  "reportedDate": "2024-01-05",
  "openDate": "2024-01-10",
  "closedDate": "2024-01-25",
  "incurredAmount": 5000.00,
  "earnedPremium": 3000.00,
  "policiesInForce": 500,
  "lineOfBusiness": "AUTO",
  "region": "SOUTH_WEST"
}
```

---

## 🔍 Database Profiles

### Development (MySQL)
```bash
# Default profile - uses application.yml
mvn spring-boot:run
```

- **Database**: MySQL 8.0+
- **Location**: localhost:3306
- **Database Name**: claiminsight_metrics
- **DDL Strategy**: validate (schema must exist)

### Testing (H2 In-Memory)
```bash
# Automatic when running tests
mvn clean test
```

- **Database**: H2 In-Memory
- **Mode**: MySQL compatibility mode
- **DDL Strategy**: create-drop (auto-create/drop per test)

---

## 🐛 Troubleshooting

### Issue: MySQL Connection Refused
**Solution**:
```bash
# Check MySQL is running
mysql -u root -p -h localhost

# Verify connection string in application.yml
# Check MYSQL_USER and MYSQL_PASSWORD environment variables
```

### Issue: Tests Failing
**Solution**:
```bash
# Run with verbose output
mvn clean test -X

# Check H2 dependency is in test scope in pom.xml
# Verify application-test.yml exists
```

### Issue: Port 8083 Already in Use
**Solution**:
```bash
# Change port in application.yml
server:
  port: 8084
```

### Issue: Build Fails with Java Version
**Solution**:
```bash
# Verify Java 17+
java -version

# Update JAVA_HOME if needed
export JAVA_HOME=/path/to/java17
```

---

## 📊 Test Statistics

| Test Class | Count | Type | Status |
|-----------|-------|------|--------|
| ClaimKPIServiceImplTest | 25+ | Unit | ✅ |
| ClaimKPIServiceImplIntegrationTest | 15+ | Integration | ✅ |
| ClaimKPIRepositoryTest | 20+ | Repository | ✅ |
| ClaimKPIControllerTest | 15+ | Controller | ✅ |
| **TOTAL** | **70+** | **All** | **✅** |

---

## 📝 Key Files

| File | Purpose |
|------|---------|
| `pom.xml` | Maven configuration with all dependencies |
| `application.yml` | MySQL development configuration |
| `application-test.yml` | H2 test configuration |
| `DATABASE_SETUP.sql` | MySQL database creation script |
| `README.md` | Comprehensive project documentation |
| `MIGRATION_AND_TESTING_GUIDE.md` | Detailed migration and testing guide |

---

## ✅ Verification Checklist

- [ ] MySQL installed and running
- [ ] Java 17+ installed
- [ ] Maven 3.8.0+ installed
- [ ] DATABASE_SETUP.sql executed
- [ ] Environment variables set (optional)
- [ ] `mvn clean test` passes all tests
- [ ] `mvn spring-boot:run` starts successfully
- [ ] Swagger UI accessible at http://localhost:8083/swagger-ui.html

---

## 🎯 Next Steps

1. **Explore API**: Visit Swagger UI at http://localhost:8083/swagger-ui.html
2. **Test Endpoints**: Use provided cURL commands or Postman
3. **Read Documentation**: Check README.md and MIGRATION_AND_TESTING_GUIDE.md
4. **Review Tests**: Study test classes for examples
5. **Deploy**: Follow deployment guide in comprehensive documentation

---

## 📞 Support

- Check troubleshooting section above
- Review test classes for usage examples
- Consult MIGRATION_AND_TESTING_GUIDE.md for detailed information
- Check application logs in console/IDE

---

**Version**: 1.0.0  
**Last Updated**: 2026-03-05  
**Status**: ✅ Ready to Use

🎉 **You're all set! Start using Claims Metrics Service!**


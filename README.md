# Credit Scoring Service

Internal banking microservice for real-time credit risk assessment and scoring. This service evaluates credit applications based on financial indicators including income, existing debt, employment history, and loan-to-income ratios.

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Data JPA** with H2 in-memory database
- **Spring Security 6.x** (basic auth, API endpoints open for development)
- **JAXB** (jakarta.xml.bind) for XML report generation
- **Spring AOP** for structured audit logging
- **Maven** build tool
- **JUnit 5** for testing

## Project Structure

```
src/main/java/com/bank/creditscoring/
├── CreditScoringApplication.java          # Application entry point
├── config/
│   └── SecurityConfig.java                # Spring Security configuration
├── aspect/
│   └── AuditAspect.java                   # AOP aspect for audit logging
├── controller/
│   ├── AuditLogController.java            # Audit log REST API endpoints
│   └── CreditScoringController.java       # REST API endpoints
├── exception/
│   └── GlobalExceptionHandler.java        # Centralized error handling
├── model/
│   ├── ApplicationStatus.java             # Enum: PENDING, APPROVED, REJECTED, etc.
│   ├── AuditLog.java                      # JPA entity for audit log entries
│   ├── CreditApplication.java             # JPA entity for credit applications
│   └── ScoringResult.java                 # Value object for scoring output
├── repository/
│   ├── AuditLogRepository.java            # Spring Data JPA repository for audit logs
│   └── CreditApplicationRepository.java   # Spring Data JPA repository
└── service/
    ├── AuditLogService.java               # Audit log creation and retrieval
    ├── CreditScoringEngine.java           # Core scoring algorithm
    ├── CreditScoringService.java          # Business logic orchestration
    └── XmlReportService.java              # JAXB-based XML report generation
```

## Prerequisites

- **Java 17** (JDK)
- **Maven 3.8+**

## Build & Run

```bash
# Build the project
mvn clean package

# Run tests
mvn test

# Start the application
mvn spring-boot:run
```

The service starts on `http://localhost:8080`.

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/credit-scoring/applications` | Submit a new credit application |
| POST | `/api/v1/credit-scoring/applications/{id}/score` | Score a pending application |
| GET | `/api/v1/credit-scoring/applications/{id}` | Get application by ID |
| GET | `/api/v1/credit-scoring/applications?applicantId={id}` | Get applications by applicant |
| GET | `/api/v1/credit-scoring/applications/status/{status}` | Get applications by status |
| GET | `/api/v1/credit-scoring/applications/{id}/report` | Get XML scoring report |
| GET | `/api/v1/credit-scoring/statistics/average-score` | Get average credit score |

## Example Request

```bash
# Submit a credit application
curl -X POST http://localhost:8080/api/v1/credit-scoring/applications \
  -H "Content-Type: application/json" \
  -d '{
    "applicantId": "APP-001",
    "applicantName": "Jan Kowalski",
    "annualIncome": 120000,
    "requestedAmount": 50000,
    "employmentYears": 7,
    "existingDebt": 15000
  }'

# Score the application
curl -X POST http://localhost:8080/api/v1/credit-scoring/applications/1/score
```

## Scoring Model

The scoring engine uses a weighted model with four factors:

| Factor | Weight | Description |
|--------|--------|-------------|
| Income | 35% | Annual income assessment |
| Debt | 30% | Debt-to-income ratio evaluation |
| Employment | 20% | Employment stability (years) |
| Loan Amount | 15% | Requested amount relative to income |

### Risk Categories

| Score Range | Category | Recommendation |
|-------------|----------|----------------|
| 750+ | LOW_RISK | Auto-approve |
| 650-749 | MODERATE_RISK | Manual review |
| 550-649 | ELEVATED_RISK | Reject |
| Below 550 | HIGH_RISK | Reject |

## Audit Logging

All data access operations on credit applications are automatically logged via Spring AOP. Audit logs capture the operation type, entity information, user context, and IP address.

### Audit Log Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/audit-logs` | Get all audit logs |
| GET | `/api/audit-logs?operationType={type}` | Filter by operation type (READ, CREATE, UPDATE, DELETE) |
| GET | `/api/audit-logs?entityType={type}` | Filter by entity type |
| GET | `/api/audit-logs?userId={id}` | Filter by user ID |
| GET | `/api/audit-logs?from={datetime}&to={datetime}` | Filter by date range (ISO 8601) |
| GET | `/api/audit-logs?entityType={type}&operationType={op}` | Filter by entity type and operation |

### Example

```bash
# Get all audit logs
curl http://localhost:8080/api/audit-logs

# Get audit logs by operation type
curl http://localhost:8080/api/audit-logs?operationType=CREATE

# Get audit logs by date range
curl "http://localhost:8080/api/audit-logs?from=2024-01-01T00:00:00&to=2024-12-31T23:59:59"
```

## Health Check

```bash
curl http://localhost:8080/actuator/health
```

## Known Technical Debt

- None — the project has been migrated to Jakarta EE namespace (jakarta.xml.bind, jakarta.persistence, jakarta.validation) and Spring Security 6.x APIs.

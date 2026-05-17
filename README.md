# Credit Scoring Service

Internal banking microservice for real-time credit risk assessment and scoring. This service evaluates credit applications based on financial indicators including income, existing debt, employment history, and loan-to-income ratios.

## Technology Stack

- **Java 11**
- **Spring Boot 2.7.18**
- **Spring Data JPA** with H2 in-memory database
- **Spring Security** (basic auth, API endpoints open for development)
- **JAXB** (javax.xml.bind) for XML report generation
- **Maven** build tool
- **JUnit 5** for testing

## Project Structure

```
src/main/java/com/bank/creditscoring/
├── CreditScoringApplication.java          # Application entry point
├── config/
│   └── SecurityConfig.java                # Spring Security configuration
├── controller/
│   └── CreditScoringController.java       # REST API endpoints
├── exception/
│   └── GlobalExceptionHandler.java        # Centralized error handling
├── model/
│   ├── ApplicationStatus.java             # Enum: PENDING, APPROVED, REJECTED, etc.
│   ├── CreditApplication.java             # JPA entity for credit applications
│   └── ScoringResult.java                 # Value object for scoring output
├── repository/
│   └── CreditApplicationRepository.java   # Spring Data JPA repository
└── service/
    ├── CreditScoringEngine.java           # Core scoring algorithm
    ├── CreditScoringService.java          # Business logic orchestration
    └── XmlReportService.java              # JAXB-based XML report generation
```

## Prerequisites

- **Java 11** (JDK)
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

## Health Check

```bash
curl http://localhost:8080/actuator/health
```

## Known Technical Debt

- Uses `javax.xml.bind` (JAXB) for XML report generation — this API was removed from the JDK in Java 11 and relies on an explicit Maven dependency. Future Java version upgrades will require migrating to `jakarta.xml.bind`.
- Uses `javax.persistence` annotations — Spring Boot 3.x / Jakarta EE migration will require updating to `jakarta.persistence`.
- Spring Security configuration uses deprecated `authorizeRequests()` — should migrate to `authorizeHttpRequests()` for Spring Security 6.x compatibility.

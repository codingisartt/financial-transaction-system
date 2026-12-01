# Financial Transaction System

A backend application for managing customers, bank accounts, financial transactions, and transaction reports.

## Technologies

- Java 21
- Spring Boot 4.2
- Spring Data JPA
- PostgreSQL 15
- Flyway
- Maven
- JUnit 5 and Mockito
- Swagger / OpenAPI
- Docker and Docker Compose

## Features

- Customer creation and management
- Bank account creation and management
- Deposit and withdrawal operations
- Money transfers between accounts
- Transaction history with filtering, pagination, and sorting
- Idempotency support to prevent duplicate transaction processing
- Transaction reporting and account movement reports
- Ledger entries for financial operations
- Transaction status tracking (SUCCESS / FAILED)
- Centralized exception handling
- Database schema management with Flyway
- Pessimistic locking for concurrent account operations

## Architecture

The application follows a **Modular Monolith** architecture. It is a single Spring Boot application organized into separate business modules:

- **Customer:** Customer management.
- **Account:** Account creation and account information.
- **Transaction:** Deposits, withdrawals, and transfers.
- **Reporting:** Transaction summaries and account movement reports.
- **Common:** Shared configuration, exceptions, and response handling.

### Technical Decisions

- **Modular Monolith:** Keeps deployment simple while separating business responsibilities into modules.
- **Database Transactions:** Spring `@Transactional` ensures financial operations are executed consistently.
- **Concurrency Control:** Pessimistic locking protects account balances during concurrent transactions.
- **Ledger Entries:** Records debit and credit movements for financial operations.
- **Idempotency:** Idempotency keys help prevent duplicate transaction processing.
- **BigDecimal:** Used for monetary calculations to avoid floating-point precision problems.
- **Flyway:** Manages database schema changes through versioned SQL migrations.

## Requirements

- Java 21
- PostgreSQL 15+ (for local execution)
- Docker Desktop (for Docker execution)
- Maven (optional, Maven Wrapper is included)

## Database Configuration

Create a PostgreSQL database:

```sql
CREATE DATABASE financial_transaction_db;
```

Set the database password as an environment variable.

**Windows PowerShell:**

```powershell
$env:DB_PASSWORD="your_database_password"
```

The application uses the following default database URL:

```text
jdbc:postgresql://localhost:5432/financial_transaction_db
```

Flyway automatically applies database migrations when the application starts.

## Running the Application Locally

1. Make sure PostgreSQL is running.
2. Create the database as described above.
3. Set the `DB_PASSWORD` environment variable.
4. Run the tests:

```powershell
.\mvnw.cmd clean test
```

5. Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

`http://localhost:8080`

## Running with Docker Compose

Make sure Docker Desktop is running.

Create a `.env` file in the project root:

```env
DB_PASSWORD=your_database_password
```

Then run:

```powershell
docker compose up --build
```

Docker Compose starts the PostgreSQL database and Spring Boot application. The database is exposed on port `5433` on the host, while the application is available on port `8080`.

To stop the containers:

```powershell
docker compose down
```

To stop the containers and remove the database volume:

```powershell
docker compose down -v
```

**Note:** The `.env` file contains local credentials and must not be committed to Git.

## API Documentation

Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

OpenAPI specification:

`http://localhost:8080/v3/api-docs`

## Main API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/customers` | Create a customer |
| GET | `/api/customers` | List customers |
| GET | `/api/customers/{id}` | Get customer details |
| POST | `/api/accounts` | Create an account |
| GET | `/api/accounts` | List accounts |
| GET | `/api/accounts/{id}` | Get account details |
| POST | `/api/transactions/deposit` | Deposit money |
| POST | `/api/transactions/withdraw` | Withdraw money |
| POST | `/api/transactions/transfer` | Transfer money |
| GET | `/api/transactions` | List and filter transactions |

Transaction operations require an `Idempotency-Key` request header.

Additional account and reporting endpoints are available through Swagger UI.


## Testing

Run all tests:
```powershell
.\mvnw.cmd clean test
```

The test suite includes:

- **8 unit tests:** Transaction service operations tested using JUnit 5 and Mockito.
- **2 integration tests:** Deposit and transfer operations tested against a real PostgreSQL test database.
- **1 application context test:** Verifies that the Spring Boot application context loads successfully.

Integration tests use a separate database named `financial_transaction_test_db` configured in `src/test/resources/application-test.yaml`.

The test database is separate from the main application database to prevent test operations from affecting application data.


## Database Migrations

Database migration scripts are located in:

```text
src/main/resources/db/migration/
```

Flyway applies versioned SQL migration scripts automatically when the application starts.

## Project Structure

```text
src/main/java/com/yui/finance/
├── account/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── repository/
│   └── service/
├── common/
│   ├── config/
│   ├── exception/
│   └── response/
├── customer/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── repository/
│   └── service/
├── reporting/
│   ├── controller/
│   ├── dto/
│   ├── repository/
│   └── service/
└── transaction/
    ├── controller/
    ├── dto/
    ├── entity/
    ├── repository/
    ├── service/
    └── strategy/

src/main/resources/
├── application.yaml
└── db/migration/

src/test/
├── java/com/yui/finance/
│   ├── FinancialTransactionSystemApplicationTests.java
│   └── transaction/
│       ├── TransactionServiceTest.java
│       └── TransactionIntegrationTest.java
└── resources/
    └── application-test.yaml

Dockerfile
docker-compose.yml
pom.xml
```

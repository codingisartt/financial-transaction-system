# Financial Transaction System

A backend application for managing customers, bank accounts, financial transactions, and transaction reports.

## Technologies

- Java 21
- Spring Boot 4
- Spring Data JPA
- PostgreSQL
- Flyway
- Maven
- JUnit 5 and Mockito
- Swagger / OpenAPI

## Features

- Customer management
- Account creation and management
- Deposit and withdrawal operations
- Money transfers between accounts
- Transaction history and filtering
- Pagination and sorting
- Idempotency support
- Transaction reporting
- Ledger entries for financial operations
- Centralized exception handling
- Database schema migration with Flyway

## Requirements

- Java 21
- PostgreSQL 15+
- Maven (or the included Maven Wrapper)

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

## Running the Application

Run the tests:

```powershell
.\mvnw.cmd clean test
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

`http://localhost:8080`

## API Documentation

Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

OpenAPI specification:

`http://localhost:8080/v3/api-docs`

## Main API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/transactions/deposit` | Deposit money |
| POST | `/api/transactions/withdraw` | Withdraw money |
| POST | `/api/transactions/transfer` | Transfer money |
| GET | `/api/transactions` | List and filter transactions |

Transaction operations require an `Idempotency-Key` request header.

Customer, account, and reporting endpoints are also available through Swagger UI.

## Testing

Run all tests:

```powershell
.\mvnw.cmd clean test
```

## Project Structure

```text
src/main/java/com/yui/finance/
├── account/
├── common/
├── customer/
├── reporting/
└── transaction/

src/main/resources/
├── application.yaml
└── db/migration/

src/test/java/com/yui/finance/
```

## Architecture

The application follows a **Modular Monolith** architecture. It is organized into four main business modules:

- **Customer:** Manages customer information.
- **Account:** Handles account creation and account information.
- **Transaction:** Manages deposits, withdrawals, and money transfers.
- **Reporting:** Provides transaction summaries and account movement reports.

### Technical Decisions

- **Modular Monolith:** A single deployable application with clearly separated business responsibilities. This keeps deployment simple while maintaining modularity.
- **Database Transactions:** Spring's `@Transactional` is used to ensure that financial operations are executed consistently.
- **Concurrency Control:** Pessimistic locking is used when accessing accounts during financial operations to prevent concurrent balance updates.
- **Ledger Entries:** Financial operations are recorded as ledger entries to maintain a transaction history.
- **Idempotency:** An idempotency key is required for transaction requests to prevent duplicate processing.
- **BigDecimal:** Used for monetary calculations to avoid floating-point precision issues.
- **Flyway:** Manages database schema changes through versioned migrations.

The application uses PostgreSQL as its relational database and Spring Data JPA for persistence.
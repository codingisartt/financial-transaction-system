# Architecture and Technical Decisions

## 1. Architecture Overview

The Financial Transaction System is designed as a **Modular Monolith** using Spring Boot.

The application runs as a single deployable service, while its business logic is separated into independent modules. This approach keeps deployment simple and maintains clear business responsibilities.

### System Architecture

```mermaid
flowchart TB
    Client[API Client / Postman]
    API[Spring Boot REST API]

    subgraph App[Modular Monolith]
        Customer[Customer Module]
        Account[Account Module]
        Transaction[Transaction Module]
        Reporting[Reporting Module]
        Common[Common Module]
    end

    DB[(PostgreSQL)]
    Flyway[Flyway Migrations]

    Client --> API
    API --> Customer
    API --> Account
    API --> Transaction
    API --> Reporting

    Customer --> DB
    Account --> DB
    Transaction --> DB
    Reporting --> DB
    Common -.-> API
    Flyway --> DB
```

### Business Modules

- **Customer:** Manages customer information.
- **Account:** Handles account creation, account details, and balances.
- **Transaction:** Processes deposits, withdrawals, and money transfers.
- **Reporting:** Provides transaction summaries and account movement reports.
- **Common:** Contains shared configuration, exception handling, and response structures.

Each business module follows a layered structure:

- Controller: Handles HTTP requests and responses.
- Service: Contains business logic.
- Repository: Handles database operations.
- Entity: Represents database tables.
- DTO: Defines request and response data structures.

## 2. Database Design

PostgreSQL is used as the relational database.

### Entity Relationship Diagram

```mermaid
erDiagram
    CUSTOMERS ||--o{ ACCOUNTS : owns
    ACCOUNTS ||--o{ TRANSACTIONS : source
    ACCOUNTS ||--o{ TRANSACTIONS : target
    TRANSACTIONS ||--o{ LEDGER_ENTRIES : generates
    ACCOUNTS ||--o{ LEDGER_ENTRIES : records

    CUSTOMERS {
        bigint id PK
        varchar name
        varchar email UK
    }

    ACCOUNTS {
        bigint id PK
        bigint customer_id FK
        varchar account_number UK
        numeric balance
        varchar currency
        varchar status
    }

    TRANSACTIONS {
        bigint id PK
        varchar transaction_number UK
        bigint source_account_id FK
        bigint target_account_id FK
        numeric amount
        varchar transaction_type
        varchar status
        varchar idempotency_key UK
        timestamp created_at
    }

    LEDGER_ENTRIES {
        bigint id PK
        bigint transaction_id FK
        bigint account_id FK
        numeric amount
        varchar entry_type
        timestamp created_at
    }
```

### Table Responsibilities

| Table | Responsibility |
|---|---|
| customers | Stores customer information |
| accounts | Stores account details and current balances |
| transactions | Stores financial transaction records |
| ledger_entries | Stores debit and credit movements |

A customer can have multiple accounts. Transactions can reference source and target accounts, while ledger entries record the financial movements associated with each transaction.

## 3. Financial Transaction Flow

### Deposit

1. The account is retrieved and locked.
2. The account status is validated.
3. A successful transaction record is created.
4. The account balance is increased.
5. A credit ledger entry is created.

### Withdrawal

1. The source account is retrieved and locked.
2. The account status is validated.
3. The available balance is checked.
4. A successful transaction record is created.
5. The account balance is decreased.
6. A debit ledger entry is created.

### Money Transfer

1. Both accounts are retrieved and locked.
2. Locks are acquired in ascending account ID order to reduce deadlock risk.
3. Both account statuses are validated.
4. The account currencies are checked.
5. The source account balance is validated.
6. A transaction record is created.
7. The source and target balances are updated.
8. Debit and credit ledger entries are created.

### Money Transfer Sequence Diagram

```mermaid
flowchart TD
    A[Transfer Request] --> B[Check Idempotency Key]
    B --> C[Lock Both Accounts]
    C --> D[Validate Account Status]
    D --> E{Same Currency?}
    E -- No --> F[Record Failed Transaction]
    E -- Yes --> G{Sufficient Balance?}
    G -- No --> F
    G -- Yes --> H[Create Transaction]
    H --> I[Update Both Balances]
    I --> J[Create Debit and Credit Ledger Entries]
    J --> K[Commit Transaction]
```

## 4. Transaction Management and Data Consistency

Spring's `@Transactional` annotation is used to ensure that financial operations are executed atomically.

For a transfer, the transaction record, both account balance updates, and ledger entries are handled within the same database transaction.

This prevents partial updates if an operation fails.

Failed transaction attempts are also recorded with a `FAILED` status where applicable.

## 5. Concurrency Control

Pessimistic write locking is implemented using JPA repository queries with `PESSIMISTIC_WRITE`.

This prevents concurrent operations from modifying the same account balance simultaneously.

For transfers, accounts are locked in ascending ID order. Using a consistent lock order helps reduce the risk of deadlocks when multiple transfers occur concurrently.

## 6. Idempotency

Transaction endpoints require an `Idempotency-Key` request header.

The key is stored with the transaction record and protected by a unique database constraint.

When a request with an existing key is received, the existing transaction is checked and returned instead of processing the same operation again.

This helps prevent duplicate deposits, withdrawals, and transfers.

## 7. Ledger Design

The ledger records financial movements separately from the current account balance.

- `CREDIT` represents money entering an account.
- `DEBIT` represents money leaving an account.

For a transfer, one debit entry is created for the source account and one credit entry is created for the target account.

Ledger entries provide a basis for account movement reports and financial summaries.

## 8. Monetary Precision

Java `BigDecimal` is used for all monetary calculations.

The database uses `NUMERIC(19,2)` for monetary values.

This avoids the precision problems associated with floating-point types such as `float` and `double`.

## 9. Database Migrations

Flyway manages database schema changes through versioned SQL migration files.

Migration scripts are stored under:

`src/main/resources/db/migration/`

Hibernate schema validation is enabled to check that the entity mappings match the database schema.

## 10. API Documentation and Deployment

REST APIs are implemented using Spring MVC.

Swagger UI and OpenAPI provide interactive API documentation.

Docker and Docker Compose are used to containerize the application and PostgreSQL database, making the development environment easier to reproduce.

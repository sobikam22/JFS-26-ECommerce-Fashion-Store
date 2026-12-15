# JFS-26 E-Commerce Fashion Store

Java Full Stack training repository (HCL). The **capstone project** is in `Project/`.
The other folders hold the daily work, assignments and labs.

## Where to look

| Folder | What it contains |
|---|---|
| `Project/` | **Capstone:** Spring Boot REST API for an online fashion store (main deliverable) |
| `HCLDailytasks/` | Daily hands-on tasks, one folder per day (Core Java, collections, streams, SQL) |
| `ASSIGNMENT/` | Module assignments |
| `LABEXERCISE/` | Lab exercises |
| `ASSESSMENT/` | Assessment answers with screenshots |

## Capstone: what the store does

Customers browse products that come in size and colour variants, filter them, keep a
wishlist and cart, check out with a mock payment, track orders and request returns within
7 days. Support staff approve returns and trigger refunds. Admins manage the catalogue and
view sales by category.

## Capstone status (updated as work progresses)

| Area | Status |
|---|---|
| Categories, products and size/colour variants (create, read, update, soft delete) | Done |
| REST verbs: GET, POST, PUT, PATCH, DELETE with proper status codes | Done |
| Orders: stock check, price snapshot, transactional rollback, optimistic locking | Done |
| Shipping cost (Strategy), payment gateways (Adapter + Factory), order creation (Builder) | Done |
| Order status flow: paid, shipped, delivered, cancelled (cancel returns the stock) | Done |
| Bestsellers report (Java streams) | Done |
| Database design: ER diagram, schema, seed data, reports (`Project/database/`) | Done |
| Unit tests: 77 (JUnit 5, Mockito) | Done |
| Filtering by size, colour and price; pagination and sorting | Planned |
| Error bodies as `ProblemDetail`; Swagger/OpenAPI documentation | Planned |
| Authentication and roles (Spring Security, JWT) | Planned |
| Cart, wishlist, returns and refunds, sales by category | Planned |
| Frontend (React) | Planned |

## Tech stack

Java 21, Spring Boot 4.1.1, Spring Data JPA (Hibernate), MySQL 8, Maven, JUnit 5, Mockito.

## Run it

1. Install JDK 21 and MySQL 8, and start MySQL.
2. Set the database password as an environment variable (it is never stored in the repo):
   - PowerShell: `$env:DB_PASSWORD='your-password'`
   - Bash: `export DB_PASSWORD='your-password'`
3. From the `Project` folder:
   ```
   cd Project
   ./mvnw spring-boot:run          # Windows: .\mvnw.cmd spring-boot:run
   ./mvnw clean test               # run the tests
   ```
   The API starts on http://localhost:8080 under `/api/v1` (for example `GET /api/v1/products`).
   The database `fashion_store_dev` is created automatically.

## Documentation in `Project/`

| File | What it explains |
|---|---|
| `docs/rest-design.md` | Every endpoint, its HTTP method, status codes, and why PUT, PATCH, DELETE and POST are used as they are |
| `docs/design-patterns.md` | Where each design pattern is used, and the known limits of the design |
| `docs/api-tests.md` | Step by step requests to try the API in Postman, with the expected results |
| `database/` | ER diagram (`er-diagram.md`), `fashion_schema.sql`, `seed.sql`, `queries.sql` (reports), `checkout_transaction.sql` |

## AI usage

How AI assistance was used, and what was corrected by hand, is recorded in
`HCLDailytasks/day11/AI-USAGE.md`.
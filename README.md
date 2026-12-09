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

## Capstone: what the store does

Customers browse products that come in size and colour variants, filter them, keep a
wishlist and cart, check out with a mock payment, track orders and request returns within
7 days. Support staff approve returns and trigger refunds. Admins manage the catalogue and
view sales by category.

## Capstone status (updated as work progresses)

| Area | Status |
|---|---|
| Product API (create, list, get, filter, search) | Done (basic version) |
| Orders: stock check, price snapshot, transactional rollback | Done, unit tested |
| Database design: ER diagram, schema, seed data, reports | Done (`Project/database/`) |
| Categories and size/colour variants | In progress |
| Cart, wishlist | Planned |
| Returns and refunds, admin sales report | Planned |
| Authentication and roles (Spring Security, JWT) | Planned |
| Swagger/OpenAPI, pagination, API versioning | Planned |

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
   The API starts on http://localhost:8080 (for example `GET /api/products`).

## Database files

`Project/database/` has the ER diagram (`er-diagram.md`), `fashion_schema.sql`, `seed.sql`,
`queries.sql` (business reports) and `checkout_transaction.sql` (stock reservation demo).

## AI usage

How AI assistance was used, and what was corrected by hand, is recorded in
`HCLDailytasks/day11/AI-USAGE.md`.

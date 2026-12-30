# Code Quality Report: Fashion Store

Tools: **JUnit 5 + Mockito** (unit tests), **MockMvc** (API tests), **@SpringBootTest** (integration), **JaCoCo** (coverage), **SonarQube** (static analysis).

## 1. Test summary
Command: `.\mvnw.cmd clean verify`

| Test type | Where | What it proves |
|---|---|---|
| Unit tests (Mockito) | `service/`, `model/`, `payment/`, `shipping/`, `exception/` | Business rules in isolation: stock, shipping fees, payment adapters, status flow, order builder |
| Web-layer tests (MockMvc) | `controller/ProductControllerTest`, `OrderControllerTest` | URLs, HTTP status codes, JSON, validation errors and the `ProblemDetail` format, with the service mocked |
| Integration tests (`@SpringBootTest`) | `integration/ShopFlowIntegrationTest` | Real controllers + services + JPA + H2: checkout reduces stock; stock error returns 409; **declined payment returns 402 and rolls the transaction back** |
| Context test | `FashionStoreApplicationTests` | The whole application starts |

Result: `Tests run: ___, Failures: 0, Errors: 0`   (fill in from the Maven output)

## 2. Coverage (JaCoCo)
Report: `Project/target/site/jacoco/index.html` (open in a browser).

| Package | Line coverage |
|---|---|
| service | ___ % |
| controller | ___ % |
| model | ___ % |
| payment / shipping | ___ % |
| exception | ___ % |
| **Total** | ___ % |

Excluded on purpose: `FashionStoreApplication` (only `main`) and `dto` (records with no logic).
Biggest gaps and what I added or will add: ____________________

## 3. SonarQube analysis
Command: see `STEPS.md`, step 8. Dashboard: `http://localhost:9000/dashboard?id=fashion-store`

| Measure | Result |
|---|---|
| Quality Gate | Passed / Failed |
| Bugs | ___ |
| Vulnerabilities | ___ |
| Security Hotspots | ___ |
| Code Smells | ___ |
| Coverage | ___ % |
| Duplications | ___ % |

### Issues found and corrections (at least three)
Copy three real findings from the Sonar "Issues" tab:

| # | Rule (key) | File:line | Severity | Why it matters | Correction |
|---|---|---|---|---|---|
| 1 | | | | | |
| 2 | | | | | |
| 3 | | | | | |

If Sonar reports fewer than three issues in the main code, also look under **Issues > Test code**, and use these improvements
that I verified in the code:

| Candidate | Where | Improvement |
|---|---|---|
| Long method | `OrderService.createOrder` (about 42 lines: validation, stock, shipping, payment, build, save) | Extract `reserveStock(...)` and `charge(...)` as private methods, so `createOrder` reads like a checklist (Sonar rule S3776 cognitive complexity / S138 method length) |
| Repeated message text | `"Name must be at most 150 characters"` and `"Description must be at most 1000 characters"` appear in 3 DTOs | Move validation messages into one `ValidationMessages` constants class |
| Missing safety net | `ddl-auto: update` in the dev profile | Use Flyway migrations and `validate` (Day 32) |

### Rules I checked by hand before the scan (all clean in `src/main`)
Unused imports, `System.out` / `printStackTrace`, catching generic `Exception` in business code, `Optional.get()` without a check,
`Collectors.toList()` (use `Stream.toList()`), commented-out code, TODO comments, public mutable fields.

## 4. Clean-code practices used
Layered architecture (controller, service, repository), constructor injection, DTO records with validation, one
`@RestControllerAdvice` for every error, `BigDecimal` for money, `final` fields, meaningful names, constants in
`StoreConstants`, design patterns only where they solve a problem (Strategy, Adapter, Factory, Builder).

## 5. Conclusion
____________________

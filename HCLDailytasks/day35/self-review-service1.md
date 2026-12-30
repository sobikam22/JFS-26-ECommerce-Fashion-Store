# Self-review: Fashion Store, Service 1 (products, variants, orders)

Checked against `code-review-checklist.md`. **Evidence** = where to point to in the code. Items marked "to confirm" depend on files that
are on my computer but may not be pushed yet: confirm them before opening the pull request.

| Area | Item | Status | Evidence / what to do |
|---|---|---|---|
| A | Layered packages, constructor injection | Pass | controller / service / repository / dto / model / exception; no `@Autowired` fields |
| A | Profiles, secrets from the environment | Pass | `application.yaml` dev, `application-prod.yaml`, `DB_PASSWORD` has no default |
| B | `/api/v1`, nouns, correct verbs, status codes | Pass | `ProductController`, `OrderController`: 201, 204, 404, 409, 402 |
| B | DTO records, entities never exposed | Pass | `dto/` records; controllers import no `model` classes |
| B | Pagination default 20, max 100, sort whitelist | Pass | `ProductService.searchProducts`, `PRODUCT_SORT_FIELDS`. **Gap:** `GET /orders` and `GET /categories` are not paged: add `Pageable` |
| C | Validation on every request DTO | Pass | all 10 request DTOs have constraints; `@Valid` on the controllers |
| C | ProblemDetail with field errors, safe 500 | Pass | `GlobalExceptionHandler` |
| D | Relationships and LAZY fetch | Pass | `Product` 1:N `Variant`, `Order` 1:N `OrderItem`, `Category` self-reference |
| D | No N+1 on the product list | Pass | `default_batch_fetch_size: 50`. **Improve:** prove it with a Hibernate-statistics test (see Day 33 `QueryCountIntegrationTest`) |
| D | Flyway migrations, `validate` | To confirm | Day 32 `fashion-store-flyway/` files: add them, then switch `ddl-auto` to `validate` |
| E (row 5) | `@Transactional` on multi-step writes | Pass | `OrderService.createOrder` (one transaction) |
| E (row 5) | Unchecked business exceptions roll back | Pass | all custom exceptions extend `RuntimeException` |
| E (row 5) | `@Version` or DB constraint | Pass | `Variant.version`; `CHECK (stock_qty >= 0)` in the SQL schema |
| E (row 5) | A test proves rollback and concurrency | Partly | Rollback: `OrderServiceTest.createOrder_whenPaymentDeclined...` and `ShopFlowIntegrationTest.checkout_whenPaymentIsDeclined...`. **Gap:** add a concurrent-requests test (two threads, last unit of stock: one 201, one 409), like Day 33 |
| E (row 6) | Money is `BigDecimal` / `DECIMAL(12,2)` | Pass | all price fields; compared with `compareTo` |
| E (row 6) | `java.time`, stored in UTC | Pass | `Order` uses `LocalDateTime.now(ZoneOffset.UTC)` |
| E (rubric 5) | Clean code, patterns used for a reason | Pass | Strategy (shipping), Adapter (payment), Factory, Builder (`Order`); constants in `StoreConstants` |
| E (rubric 5) | **Order status is a `String`** | Gap | An `OrderStatus` enum exists but the column is a `String`: map it with `@Enumerated(EnumType.STRING)` |
| E (rubric 6) | Modern Java | Pass | records for DTOs, streams in services and reports, `Optional.orElseThrow`, `.toList()` |
| E (rubric 5) | SonarQube rating A | To confirm | run the scan (see the testing and code-quality steps) and note the rating |
| F | Swagger summaries, examples, error codes | To confirm | Day 31 files: `OpenApiConfig` + `@Tag`/`@Operation` on the 16 endpoints. Not yet in the pushed code |
| F | README (setup, endpoints, decisions) | Gap | `Project/README.md` still lists old URLs and a cart that does not exist: update it |
| G | Unit tests, MockMvc tests, integration test | To confirm | 91 pushed tests; controller and integration tests are in the testing pack: push them |
| G | Service coverage 70% or more | To confirm | JaCoCo plugin from the testing pack, then `.\mvnw.cmd clean verify` |
| H | Feature branch, small commits | Gap | earlier commits were large: use a feature branch and one fix per commit from now on |

## Closing the gaps (in this order)
1. Push the testing pack and run `clean verify`: coverage, JaCoCo and Sonar results.
2. Add the Day 31 Swagger files; check Swagger UI.
3. Add Day 32 Flyway migrations; switch `ddl-auto` to `validate`.
4. Page `GET /orders` and `GET /categories`.
5. `@Enumerated` for `Order.status`.
6. Add the concurrent-checkout test.
7. Update `Project/README.md`.
8. Open the pull request with `pull-request-template.md`.

# Code review checklist: Spring Boot service

Use for a partner's service and for my own. Mark each line **Pass / Fail / N.A.** and note the file and line for every Fail.

## A. Structure and Spring core
- [ ] Packages: controller / service / repository / dto / entity / exception (and config)
- [ ] Constructor injection, `final` dependencies, no `@Autowired` fields
- [ ] Profiles for dev/test (and prod); secrets come from environment variables
- [ ] No business logic in controllers; no HTTP types in services

## B. REST design
- [ ] `/api/v1/...`, plural nouns, no verbs; correct HTTP methods
- [ ] Status codes: 201 (+ `Location`), 204, 400, 404, 409
- [ ] Request and response DTOs (records); entities never exposed
- [ ] List endpoints paginated (default 20, max 100) and sort fields whitelisted

## C. Validation and errors
- [ ] Bean Validation on every request DTO; `@Valid` on every `@RequestBody`
- [ ] One `@RestControllerAdvice` returning `ProblemDetail` with field errors
- [ ] No stack traces in responses; no 500 for bad input

## D. JPA and persistence
- [ ] Correct relationships (owning side, `mappedBy`, cascade only for true children), `LAZY` fetch
- [ ] No N+1 in list endpoints (fetch join / batch size); queries verified
- [ ] Schema changes are Flyway migrations; `ddl-auto` is `validate` outside development
- [ ] Database constraints back up the validation (unique, not null, check, foreign keys)

## E. Concept Mandate rows 5 to 6
**Row 5: NFR-05 Reliability**
- [ ] Every multi-table write is `@Transactional`; reads use `readOnly = true`
- [ ] Business exceptions are unchecked (so they roll back) or `rollbackFor` is set
- [ ] Concurrency-sensitive rows use `@Version` or a DB constraint (for example `CHECK stock >= 0`)
- [ ] A test proves it: a rollback test and/or a concurrent-requests test

**Row 6: NFR-06 Data integrity**
- [ ] Money is `BigDecimal` / `DECIMAL(12,2)`, compared with `compareTo`, never `double`
- [ ] Dates and times use `java.time`; timestamps are stored in UTC
- [ ] Rounding is explicit (`RoundingMode.HALF_UP`) where money is calculated

**Capstone rubric 5 and 6 (if that is the mandate)**
- [ ] Clean code: meaningful names, no magic numbers (constants), short methods, SOLID where it helps, patterns used for a real reason
- [ ] Modern Java: records for DTOs, streams where clearer than loops, `Optional` instead of null, `java.time`, `switch` expressions
- [ ] SonarQube: no blocker/critical issues (target rating A)

## F. Documentation
- [ ] Swagger/OpenAPI: summaries, examples and error responses on every endpoint
- [ ] README explains setup, endpoints and design decisions

## G. Tests
- [ ] Unit tests (JUnit 5 + Mockito) for service rules, including failure cases
- [ ] MockMvc tests for 2xx and 4xx (and 401/403 once security exists)
- [ ] At least one integration test; service-layer coverage is 70% or more (JaCoCo)

## H. Git hygiene
- [ ] Feature branch, small commits with clear messages, no secrets, `.gitignore` correct

## Severity prefixes for comments
`[must]` blocks merge, `[should]` strongly recommended, `[nit]` style, `[question]` I do not understand, `[praise]` something good.

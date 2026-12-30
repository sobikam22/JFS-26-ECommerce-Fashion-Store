## What
Finishes Service 1 (products, variants, orders): all endpoints, validation, JPA, Swagger and the transactional checkout flow.

## Why
Day 35 consolidation of Module 6, and the Concept Mandate rows 5 and 6 (reliability and data integrity).

## How it works
- Layers: controller, service, repository, DTO records
- Checkout is one `@Transactional` method; `Variant` has `@Version`; money is `BigDecimal`; times are UTC
- Errors are returned as `ProblemDetail`
- (list the main changes in this PR)

## How I tested it
- [ ] `.\mvnw.cmd clean verify` is green (unit, MockMvc and integration tests)
- [ ] JaCoCo service-layer coverage: ___ %
- [ ] Manual checks in Swagger UI / Postman: success, 400, 404, 409, 402
- [ ] SonarQube: no blocker or critical issues

## Known issues / not done
- Security (JWT) is the next module

## Review requirements
Please check against `code-review-checklist.md` (sections A to G). Review comments use the prefixes [must] [should] [nit] [question] [praise].

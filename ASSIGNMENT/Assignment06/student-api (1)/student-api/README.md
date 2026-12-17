# Student Records REST API

Spring Boot 3.3 / Java 17 service for managing student records (H2 in-memory DB, Spring Data JPA, Bean Validation, springdoc OpenAPI).

## Run

```bash
mvn spring-boot:run          # starts on http://localhost:8080
mvn test                     # runs the integration tests (endpoint evidence)
./scripts/smoke-test.sh | tee docs/test-evidence.txt   # curl walkthrough against the running server
```

| Resource | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| H2 console | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:studentdb`, user `sa`, empty password) |

## Endpoints

| Method | Path | Purpose | Success | Errors |
|---|---|---|---|---|
| GET | `/api/v1/students?course=&page=&size=` | Paged list, optional course filter | 200 | 400 |
| GET | `/api/v1/students/{id}` | Fetch one | 200 | 404 |
| POST | `/api/v1/students` | Create | 201 + `Location` | 400, 409 |
| PUT | `/api/v1/students/{id}` | Replace (all fields required) | 200 | 400, 404, 409 |
| PATCH | `/api/v1/students/{id}` | Partial update (only supplied fields) | 200 | 400, 404, 409 |
| DELETE | `/api/v1/students/{id}` | Delete | 204 | 404 |

### Request (POST / PUT)
```json
{
  "firstName": "Asha",
  "lastName": "Kumar",
  "email": "asha.kumar@example.com",
  "dateOfBirth": "2004-05-17",
  "course": "Computer Science",
  "gpa": 3.75
}
```
Rules: `firstName`, `lastName` (<=50), `email` (valid, <=120, unique, stored lower-case), `dateOfBirth` (past date), `course` (<=80) are required; `gpa` is optional, 0.00 to 4.00.

### Request (PATCH)
```json
{ "course": "Data Science", "gpa": 3.9 }
```

### Response (201 / 200)
```json
{
  "id": 1, "firstName": "Asha", "lastName": "Kumar", "email": "asha.kumar@example.com",
  "dateOfBirth": "2004-05-17", "course": "Computer Science", "gpa": 3.75,
  "createdAt": "2026-12-17T10:15:30Z", "updatedAt": "2026-12-17T10:15:30Z"
}
```

### List response (200)
```json
{ "content": [ { "...": "student" } ], "page": 0, "size": 10, "totalElements": 1, "totalPages": 1 }
```

### Error response (every failure uses this shape)
```json
{
  "timestamp": "2026-12-17T10:15:30Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/students",
  "fieldErrors": [
    { "field": "email", "message": "email must be a valid address", "rejectedValue": "bad" }
  ]
}
```

| Status | When |
|---|---|
| 400 | Bean Validation failure, malformed JSON, bad date format, invalid paging/param type |
| 404 | Unknown student id or unknown URL |
| 405 / 415 | Wrong HTTP method / wrong Content-Type |
| 409 | Duplicate email (or DB integrity conflict) |
| 500 | Unexpected error (generic message, details only in the log) |

## Architecture

```
HTTP  ->  Controller  ->  Service  ->  Repository  ->  DB
          (DTOs)         (Entities)     (Entities)
              \__ GlobalExceptionHandler (@ControllerAdvice) turns exceptions into ApiError responses
```

| Package | Responsibility |
|---|---|
| `controller` | HTTP only: routing, `@Valid` on request bodies, status codes, `Location` header, OpenAPI annotations. No business logic. |
| `service` | Business rules (unique email, not-found), transaction boundaries (`@Transactional`). No HTTP types. |
| `repository` | Spring Data JPA interface; persistence queries only. |
| `entity` | `Student` JPA model. Never returned to clients. |
| `dto` | API contract: `StudentRequest` (POST/PUT), `StudentPatchRequest` (all-optional, validated only when present), `StudentResponse`, `PageResponse`. Validation annotations live here. |
| `mapper` | DTO <-> entity conversion, including PUT (overwrite) vs PATCH (merge non-null) semantics and email normalisation. |
| `exception` | Domain exceptions, `ApiError` body, and `GlobalExceptionHandler`. |
| `config` | OpenAPI metadata. |

Design decisions
- **DTOs separate from the entity** so the public contract can evolve independently of the schema, and clients cannot set `id` or timestamps.
- **PUT vs PATCH**: PUT uses the same strict DTO as POST (full replacement); PATCH uses a nullable DTO so absent fields are left unchanged while supplied fields are still validated.
- **Centralised errors**: controllers and services just throw; one `@ControllerAdvice` maps everything to a consistent JSON body. A unique constraint on `email` backs the service-level check against races (surfaces as 409).
- **Validation at the edge**: `@Valid` for bodies, `@Validated` + constraints for query params.
- **Pagination** with a custom envelope so the JSON shape does not depend on Spring internals.

## Test evidence
- `mvn test` runs `StudentApiIntegrationTest` (MockMvc + real Spring context + H2): create, validation errors, malformed JSON, duplicate email, get/list/paging, PUT, PATCH, DELETE, 404 paths, OpenAPI document.
- `scripts/smoke-test.sh` exercises every endpoint with curl against the running server; redirect its output into `docs/test-evidence.txt`.
- Take Swagger UI screenshots at `/swagger-ui.html` (use "Try it out" on each operation) for the documentation submission.

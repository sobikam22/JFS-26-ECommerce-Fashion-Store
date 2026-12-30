# REST + validation review checklist

Tick each line while reading the generated code. Every **No** goes into `AI-USAGE.md`.

## URLs and verbs
- [ ] Base path is versioned: `/api/v1/...`
- [ ] URLs are plural nouns (`/publishers`), with no verbs (`/getAll`, `/create`, `/delete/5`)
- [ ] Correct method: POST create, GET read, PUT replace, PATCH partial update, DELETE remove
- [ ] State-changing actions that are not CRUD use `POST /resource/{id}/action` (e.g. `/loans/5/return`)

## Status codes
- [ ] Create returns **201** (with a `Location` header)
- [ ] Delete returns **204** with no body (not 200 and the text "deleted")
- [ ] Missing resource returns **404**, never 500 (`Optional.get()` is a red flag)
- [ ] Bad input returns **400**; duplicate or rule violation returns **409**

## DTOs
- [ ] The entity is never used as a request body or a response body
- [ ] Request and response DTOs are separate (the client cannot send `id`)
- [ ] DTOs are records; no sensitive fields in responses

## Validation
- [ ] `@Valid` on every `@RequestBody`
- [ ] Constraints on every field (`@NotBlank`, `@Size`, `@Email`, `@Positive`, `@Min`/`@Max`, `@Pattern`)
- [ ] Optional fields are really optional; required fields are `@NotNull`/`@NotBlank`
- [ ] Business rules the annotations cannot express are checked in the service (uniqueness, state)
- [ ] Invalid input never produces a 500

## Layers and dependency injection
- [ ] Controller only maps HTTP to the service (no repository calls, no business rules)
- [ ] Service holds the business logic; repository only talks to the database
- [ ] **Constructor injection**; no `@Autowired` on fields
- [ ] Dependencies are `final`

## JPA and transactions
- [ ] Multi-step writes are `@Transactional`; reads use `readOnly = true`
- [ ] List endpoints are **paginated** (default 20, max 100) and sortable on whitelisted fields
- [ ] No N+1 (fetch join, `@EntityGraph` or batch size); relations are `LAZY`
- [ ] Money is `BigDecimal`, times are `java.time` in UTC
- [ ] Concurrency-sensitive rows use `@Version` or a database constraint
- [ ] Database constraints (unique, not null, check) match the validation rules

## Errors and logging
- [ ] A `@RestControllerAdvice` returns `ProblemDetail` with field errors
- [ ] No `catch (Exception e)` that swallows the error; no stack traces sent to the client
- [ ] No passwords, tokens or personal data in logs

## Security and quality
- [ ] No secrets in code or properties committed to Git
- [ ] No SQL built with string concatenation
- [ ] Meaningful names; no magic numbers; methods are short
- [ ] Tests exist for success **and** failure cases (400, 404, 409)

## Documentation
- [ ] `@Tag` / `@Operation` on the controller; error responses documented

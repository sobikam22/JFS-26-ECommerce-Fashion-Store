# Prompts

## 1. Daily task: the one prompt (Books API, new `Publisher` module)
Paste into Copilot Chat as a single message:

```
Generate a complete CRUD module "Publisher" for an existing Spring Boot 4 / Java 21 / Spring Data JPA / MySQL project
(base package com.hcl.books, API base path /api/v1).

Entity Publisher: id (Long, generated), name (required, max 100, unique), country (required, max 60),
website (optional, valid URL, max 200), foundedYear (optional, 1400 to the current year).

Create: entity, repository, request/response DTOs, service, controller, and a Flyway migration.

Requirements:
- Layers: controller -> service -> repository. No business logic in the controller.
- Constructor injection only.
- DTOs as Java records; never expose the entity.
- Bean Validation on the request DTO and @Valid on the controller parameter.
- Endpoints: POST /publishers, GET /publishers (paginated and sorted, default size 20, max 100),
  GET /publishers/{id}, PUT /publishers/{id}, DELETE /publishers/{id}.
- Correct status codes: 201 with Location on create, 200, 204 on delete, 404 if not found, 409 if the name already exists.
- Service methods that write data must be @Transactional; read methods @Transactional(readOnly = true).
- Throw custom unchecked exceptions; assume a @RestControllerAdvice returning ProblemDetail already exists.
- Add OpenAPI annotations (@Tag, @Operation) to the controller.
- Add JUnit 5 + Mockito tests for the service.
```

## 2. Project task: template for my second module
Replace the bracketed parts:
```
Generate the boilerplate for the module "[Module name]" in my Spring Boot 4 / Java 21 project (package [base package],
API path /api/v1/[plural]). Entity fields: [list each field with type, constraints and relationships].
Use the same rules as above: layers, constructor injection, DTO records, Bean Validation, pagination (default 20, max 100),
correct status codes, @Transactional, custom exceptions, OpenAPI annotations, Flyway migration, Mockito service tests.
Money uses BigDecimal and times use java.time (UTC).
```

## 3. Follow-up prompts while reviewing
- "Explain this controller line by line. Which REST or validation rules does it break?"
- "Rewrite this controller to use DTO records instead of the entity. Keep the same endpoints."
- "Add pagination and sorting (whitelisted sort fields) to this list endpoint."
- "Which of these methods modify data but have no @Transactional?"
- "Write MockMvc tests for the 400, 404 and 409 cases of this controller."

# Day 30: Validation and Error Handling

**Topics:** `@Valid` and constraints, `@RestControllerAdvice`, custom error responses, `ProblemDetail`.
**Task:** add validation to the Books API DTOs, a global handler returning `ProblemDetail` with a list of field errors,
and a custom `@ValidIsbn` annotation.
**Verification:** invalid input returns **400 ProblemDetail, never 500**.

## What I learned

### Bean Validation annotations
| Annotation | Checks | Note |
|---|---|---|
| `@NotNull` | value is not null | works on any type |
| `@NotBlank` | text is not null, not empty, not only spaces | Strings only |
| `@NotEmpty` | text or collection is not null and not empty | |
| `@Size(min,max)` | text length / collection size | null passes |
| `@Min` / `@Max` | number range | |
| `@Positive` | number > 0 | |
| `@Email` | looks like an email | null passes |
| `@Future` / `@Past` | date is in the future / past | e.g. a release date |
| `@Pattern(regexp)` | text matches a regex | |

Two rules: (1) **null passes every constraint except `@NotNull`/`@NotBlank`/`@NotEmpty`**, so PATCH DTOs have no `@NotNull`
and only the fields that are sent get validated. (2) `@Valid` on the controller parameter turns validation on.

### Custom validator (`@ValidIsbn`): three parts
1. **Annotation** `ValidIsbn` (needs `message`, `groups`, `payload`) with `@Constraint(validatedBy = IsbnValidator.class)`.
2. **Validator** `IsbnValidator implements ConstraintValidator<ValidIsbn, String>` holding the rule (ISBN-10 / ISBN-13 check digit).
   It returns `true` for null/blank, because `@NotBlank` already reports those.
3. **Use it** on a DTO field: `@NotBlank @ValidIsbn String isbn`.

### Validation groups (concept)
Different rules for different operations on the same DTO:
```java
interface OnCreate {}  interface OnUpdate {}
record BookDto(@Null(groups = OnCreate.class) @NotNull(groups = OnUpdate.class) Long id, ...) {}
// controller: @Validated(OnCreate.class) @RequestBody BookDto dto
```
In this project I used separate DTOs instead (`BookRequest` for POST/PUT, `BookPatchRequest` for PATCH), which is simpler.

### Global error handling with ProblemDetail
`@RestControllerAdvice` + `@ExceptionHandler` turns every exception into one JSON format (RFC 9457,
`application/problem+json`): `type`, `title`, `status`, `detail`, `instance`, and my own `timestamp`. Validation errors add
an `errors` list: `field`, `message`, `rejectedValue`.

| Exception | Status |
|---|---|
| `MethodArgumentNotValidException` (@Valid failed) | 400 + `errors` list |
| `HttpMessageNotReadableException` (broken JSON, wrong type) | 400 |
| `MethodArgumentTypeMismatchException` (`/books/abc`) | 400 |
| `MissingServletRequestParameterException` | 400 |
| `BadRequestException` (empty PATCH) | 400 |
| `ResourceNotFoundException`, `NoResourceFoundException` | 404 |
| `HttpRequestMethodNotSupportedException` | 405 |
| `HttpMediaTypeNotAcceptableException` | 406 (no body) |
| `DuplicateResourceException`, `DataIntegrityViolationException` | 409 |
| `HttpMediaTypeNotSupportedException` | 415 |
| any other `Exception` | 500, safe message; real cause only in the log |

## What I built (`books-api`, extends Day 29)
- `dto/` with constraints: `AuthorRequest`, `BookRequest` (POST/PUT), `BookPatchRequest` (PATCH, all optional).
- `validation/ValidIsbn` + `IsbnValidator` (custom rule, accepts hyphens and spaces).
- `exception/GlobalExceptionHandler` with the table above, `BadRequestException`, `DuplicateResourceException`.
- `BookService`: ISBN stored normalised, duplicate-ISBN check (409), empty PATCH rejected (400).
- `@Valid` on every `@RequestBody` in both controllers.

## How to run
Open `books-api` in IntelliJ (File > Open > `pom.xml`), SDK 21, run `BooksApiApplication`, then run `requests.http`.

## How to test
Run every request in `books-api/requests.http`. Each should return the status written above it and a `ProblemDetail` body
(see `error-samples.md`). Valid ISBNs to try: `9780134685991`, `978-0-306-40615-7`, `0-306-40615-2`.
Check the **verification**: no request in that file returns 500.

## Applied to the Fashion Store project
1. **Validation on every request DTO:** already in place. All 10 request DTOs (`ProductRequestDTO`, `ProductUpdateDTO`,
   `ProductPatchDTO`, `VariantRequestDTO`, `VariantUpdateDTO`, `StockUpdateDTO`, `CategoryRequestDTO`, `OrderRequestDTO`,
   `OrderItemRequestDTO`, `OrderStatusUpdateDTO`) have constraints.
2. **Global handler with ProblemDetail:** already in place (`GlobalExceptionHandler`).
3. **One custom validator for a business rule:** add the files in `fashion-store-additions/`:
   - Copy `ValidSku.java` and `SkuValidator.java` into
     `Project/src/main/java/com/ecommerce/fashion_store/validation/` (create the `validation` package).
   - Copy `SkuValidatorTest.java` into `Project/src/test/java/com/ecommerce/fashion_store/validation/`.
   - In `VariantRequestDTO`, add the annotation under the existing SKU rules and import
     `com.ecommerce.fashion_store.validation.ValidSku`:
     ```java
     @NotBlank(message = "SKU is required")
     @Size(max = 40, message = "SKU must be at most 40 characters")
     @ValidSku
     String sku,
     ```
   - Test: `POST /api/v1/products/1/variants` with `"sku": "bad sku"` returns `400` with an `errors` entry for `sku`;
     `"SH-001-M-NEW"` is accepted. Every SKU already in `seed.sql` matches the rule.
   - Run `.\mvnw.cmd clean test`.

## Key points to remember
- Validation is the first line of defence (400); database constraints are the second.
- One `@RestControllerAdvice` gives every error the same shape, and the client never sees a stack trace.
- A custom constraint = annotation + validator + usage.
- Client mistakes are 4xx; only our own bugs are 500.

## Screenshots to add (folder `output/`)
`01-validation-list.png`, `02-invalid-isbn.png`, `03-patch-invalid.png`, `04-malformed-json.png`, `05-404.png`,
`06-409-duplicate.png`, `07-sku-validation-fashion-store.png`

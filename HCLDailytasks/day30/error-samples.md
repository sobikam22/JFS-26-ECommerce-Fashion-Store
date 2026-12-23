# Day 30: Error response samples

Every error from the Books API has the same shape: a **ProblemDetail** (RFC 9457,
`Content-Type: application/problem+json`) with `type`, `title`, `status`, `detail`, `instance`, plus a
`timestamp`. Validation errors add an `errors` list with one entry per invalid field.
Bad input from a client is always a **4xx**, never a 500.

| # | Situation | Status |
|---|---|---|
| 1 | Several invalid fields (validation) | 400 |
| 2 | Invalid ISBN (custom `@ValidIsbn`) | 400 |
| 3 | PATCH with an invalid value | 400 |
| 4 | PATCH with an empty body | 400 |
| 5 | Broken JSON | 400 |
| 6 | Wrong type in the URL (`/books/abc`) | 400 |
| 7 | Book not found | 404 |
| 8 | Unknown URL | 404 |
| 9 | Duplicate ISBN | 409 |
| 10 | Method not supported | 405 |
| 11 | Wrong `Content-Type` | 415 |
| 12 | Unsupported `Accept` | 406 (no body) |
| 13 | Unexpected server error | 500 |

The order of the entries inside `errors` can vary. The `timestamp` value changes on every call.

---

## 1. Several invalid fields: 400
`POST /api/v1/authors/1/books`
```json
{ "title": "", "isbn": "123", "price": -5, "pages": 0 }
```
Response `400 Bad Request`:
```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more fields are invalid.",
  "instance": "/api/v1/authors/1/books",
  "timestamp": "2026-12-22T10:15:30.123456Z",
  "errors": [
    { "field": "title", "message": "Title is required", "rejectedValue": "" },
    { "field": "isbn",  "message": "Invalid ISBN: must be a valid ISBN-10 or ISBN-13 (the check digit is wrong)", "rejectedValue": "123" },
    { "field": "price", "message": "Price must be greater than zero", "rejectedValue": -5 },
    { "field": "pages", "message": "Pages must be at least 1", "rejectedValue": 0 }
  ]
}
```

## 2. Invalid ISBN (custom validator): 400
`POST /api/v1/authors/1/books`
```json
{ "title": "Bad ISBN", "isbn": "978-0-306-40615-8", "price": 100, "pages": 10 }
```
Response `400 Bad Request`:
```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more fields are invalid.",
  "instance": "/api/v1/authors/1/books",
  "timestamp": "2026-12-22T10:16:02.411872Z",
  "errors": [
    { "field": "isbn", "message": "Invalid ISBN: must be a valid ISBN-10 or ISBN-13 (the check digit is wrong)", "rejectedValue": "978-0-306-40615-8" }
  ]
}
```
(`978-0-306-40615-7` is accepted. Only the last digit differs.)

## 3. PATCH with an invalid value: 400
`PATCH /api/v1/books/1` with `{ "price": -1 }`
```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more fields are invalid.",
  "instance": "/api/v1/books/1",
  "timestamp": "2026-12-22T10:16:40.002114Z",
  "errors": [
    { "field": "price", "message": "Price must be greater than zero", "rejectedValue": -1 }
  ]
}
```
Only the fields that were sent are validated, because a missing field is `null` and `null` passes the PATCH rules.

## 4. PATCH with an empty body: 400
`PATCH /api/v1/books/1` with `{ }`
```json
{
  "type": "about:blank",
  "title": "Bad request",
  "status": 400,
  "detail": "Send at least one field to update",
  "instance": "/api/v1/books/1",
  "timestamp": "2026-12-22T10:17:05.918330Z"
}
```

## 5. Broken JSON: 400
`POST /api/v1/authors/1/books` with `{ "title": "x",`
```json
{
  "type": "about:blank",
  "title": "Malformed request",
  "status": 400,
  "detail": "The request body is missing, is not valid JSON/XML, or has a value of the wrong type.",
  "instance": "/api/v1/authors/1/books",
  "timestamp": "2026-12-22T10:17:41.730215Z"
}
```
The same response is returned when `price` is sent as text (`"price": "cheap"`).

## 6. Wrong type in the URL: 400
`GET /api/v1/books/abc`
```json
{
  "type": "about:blank",
  "title": "Invalid parameter",
  "status": 400,
  "detail": "The value of 'id' has the wrong type.",
  "instance": "/api/v1/books/abc",
  "timestamp": "2026-12-22T10:18:10.554901Z"
}
```

## 7. Book not found: 404
`GET /api/v1/books/999`
```json
{
  "type": "about:blank",
  "title": "Resource not found",
  "status": 404,
  "detail": "Book not found with id 999",
  "instance": "/api/v1/books/999",
  "timestamp": "2026-12-22T10:18:44.120377Z"
}
```

## 8. Unknown URL: 404
`GET /api/v1/nothing-here`
```json
{
  "type": "about:blank",
  "title": "Not found",
  "status": 404,
  "detail": "There is nothing at this URL.",
  "instance": "/api/v1/nothing-here",
  "timestamp": "2026-12-22T10:19:02.667845Z"
}
```

## 9. Duplicate ISBN: 409
`POST /api/v1/authors/1/books` with an ISBN that already exists (`"isbn": "978-0-13-468599-1"`)
```json
{
  "type": "about:blank",
  "title": "Duplicate resource",
  "status": 409,
  "detail": "A book with ISBN 9780134685991 already exists",
  "instance": "/api/v1/authors/1/books",
  "timestamp": "2026-12-22T10:19:30.301288Z"
}
```
The ISBN is normalised (hyphens removed) before it is compared and stored.

## 10. Method not supported: 405
`DELETE /api/v1/authors`
```json
{
  "type": "about:blank",
  "title": "Method not allowed",
  "status": 405,
  "detail": "This URL does not support DELETE.",
  "instance": "/api/v1/authors",
  "timestamp": "2026-12-22T10:19:58.845019Z"
}
```

## 11. Wrong Content-Type: 415
`POST /api/v1/authors` with `Content-Type: text/plain`
```json
{
  "type": "about:blank",
  "title": "Unsupported media type",
  "status": 415,
  "detail": "Send the body as application/json or application/xml.",
  "instance": "/api/v1/authors",
  "timestamp": "2026-12-22T10:20:21.470562Z"
}
```

## 12. Unsupported Accept header: 406
`GET /api/v1/books/1` with `Accept: text/csv`

`406 Not Acceptable` with an **empty body**. The client said it can only read a format the server does not produce, so
the server cannot write an error body the client could read.

## 13. Unexpected server error: 500
A real bug on the server side (the exact cause is only written to the server log, never sent to the client):
```json
{
  "type": "about:blank",
  "title": "Internal server error",
  "status": 500,
  "detail": "Something went wrong. Please try again later.",
  "instance": "/api/v1/books/1",
  "timestamp": "2026-12-22T10:20:50.016733Z"
}
```

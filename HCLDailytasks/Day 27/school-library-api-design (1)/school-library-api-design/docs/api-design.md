# API Design Table

| Resource | Method | URL | Purpose | Success | Likely errors |
|---|---|---|---|---|---|
| Books | GET | `/v1/books?q=&author=&category=&available=true&page=&per_page=` | Search/list titles | 200 | 400 bad filter, 401 |
| | POST | `/v1/books` | Add a title (librarian) | 201 + `Location` | 400, 401, 403, 409 duplicate ISBN, 422 |
| | GET | `/v1/books/{bookId}` | Get one title | 200 | 404 |
| | PATCH | `/v1/books/{bookId}` | Edit some fields | 200 | 400, 403, 404, 422 |
| | DELETE | `/v1/books/{bookId}` | Remove title | 204 | 403, 404, 409 if copies are on loan |
| Copies | GET | `/v1/books/{bookId}/copies` | List physical copies | 200 | 404 |
| | POST | `/v1/books/{bookId}/copies` | Register a new copy | 201 | 403, 404, 422 |
| | PATCH | `/v1/copies/{copyId}` | Update condition/status (lost, damaged) | 200 | 403, 404, 422 |
| Members | GET | `/v1/members?grade=&status=` | List members (staff only) | 200 | 401, 403 |
| | POST | `/v1/members` | Register member | 201 | 400, 409 duplicate ID, 422 |
| | GET | `/v1/members/{memberId}` | Get profile (self or staff) | 200 | 403, 404 |
| | PATCH | `/v1/members/{memberId}` | Update profile or deactivate (`status`) | 200 | 403, 404, 422 |
| Loans | POST | `/v1/loans` body `{copyId, memberId}` | Check out a copy | 201 + `Location` | 404, 409 copy already out / limit reached / unpaid fines, 422 |
| | GET | `/v1/loans?memberId=&status=overdue` | List loans | 200 | 400, 403 |
| | GET | `/v1/loans/{loanId}` | Get one loan | 200 | 404 |
| | PATCH | `/v1/loans/{loanId}` body `{status:"returned"}` | Return a copy | 200 | 404, 409 already returned |
| | POST | `/v1/loans/{loanId}/renewals` | Renew (action as sub-resource) | 201 | 404, 409 reserved by someone else / max renewals |
| Reservations | POST | `/v1/reservations` body `{bookId, memberId}` | Place hold | 201 | 404, 409 already held, 422 |
| | GET | `/v1/members/{memberId}/reservations` | A member's holds | 200 | 403, 404 |
| | DELETE | `/v1/reservations/{id}` | Cancel hold | 204 | 403, 404 |
| Fines | GET | `/v1/members/{memberId}/fines?status=unpaid` | A member's fines | 200 | 403, 404 |
| | POST | `/v1/fines/{fineId}/payments` | Record payment | 201 | 404, 409 already paid, 422 |

## Status code cheat sheet

| Code | Meaning |
|---|---|
| 200 | OK |
| 201 | Created (include `Location` header) |
| 204 | No Content |
| 400 | Malformed request |
| 401 | Not logged in |
| 403 | Logged in but not allowed |
| 404 | Not found |
| 409 | Conflict with current state |
| 422 | Valid JSON but fails validation |
| 429 | Rate limited |

## Standard error body

```json
{
  "error": {
    "code": "COPY_ALREADY_ON_LOAN",
    "message": "Copy 88 is on loan until 2026-12-30.",
    "details": []
  }
}
```

# School Library REST API: Design Review

A paper design of a REST API for a school library, plus a critique of 10 badly designed endpoints and their fixes.

## Contents

| File | What it is |
|---|---|
| [`docs/api-design.md`](docs/api-design.md) | Resource design table (URLs, methods, status codes, errors) |
| [`docs/bad-endpoints-critique.md`](docs/bad-endpoints-critique.md) | 10 bad endpoints, what is wrong, and the fixed versions |
| [`docs/review-checklist.md`](docs/review-checklist.md) | Reusable API review checklist |
| [`openapi.yaml`](openapi.yaml) | OpenAPI 3.0 spec of the design (paste into https://editor.swagger.io to view) |

## Design principles

- Nouns, not verbs; plural collection names
- The HTTP method carries the action
- JSON bodies, versioned under `/v1`
- Auth via `Authorization: Bearer <token>` (never in the URL)
- Honest status codes and one standard error body

## Resources

`books` (catalog title), `copies` (physical item), `members`, `loans`, `reservations`, `fines`

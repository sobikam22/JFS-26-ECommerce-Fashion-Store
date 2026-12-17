# REST design of the fashion store API

All endpoints are under `/api/v1`. Resources are nouns in the plural, and the HTTP method says what to do.

| Method and path | What it does | Success | Errors | Safe? | Idempotent? |
|---|---|---|---|---|---|
| `GET /products` | Search active products: filters (category, name, size, colour, price range), paging and sorting. Returns a page | 200 | 400 | yes | yes |
| `GET /products/{id}` | Read one active product | 200 | 404 | yes | yes |
| `POST /products` | Create a product with variants | 201 | 400, 404, 409 | no | no |
| `PUT /products/{id}` | Replace name, description, category | 200 | 400, 404 | no | **yes** |
| `PATCH /products/{id}` | Change only the fields sent (also hide or restore) | 200 | 400, 404 | no | yes |
| `DELETE /products/{id}` | Soft delete (hide) | 204 | 404 | no | **yes** |
| `POST /products/{id}/variants` | Add a variant | 201 | 400, 404, 409 | no | no |
| `PUT /products/{pid}/variants/{vid}` | Replace size, colour, price | 200 | 400, 404, 409 | no | yes |
| `PATCH /products/{pid}/variants/{vid}/stock` | Set the exact stock | 200 | 400, 404 | no | yes |
| `POST /orders` | Place and pay for an order | 201 | 400, 402, 404, 409 | no | no |
| `GET /orders`, `/orders/{id}` | Read orders | 200 | 404 | yes | yes |
| `PATCH /orders/{id}/status` | Move the order along its life cycle | 200 | 400, 404, 409 | no | no (see below) |
| `GET /reports/bestsellers` | Top products by units sold | 200 | 400 | yes | yes |

## Decisions worth explaining

- **PUT vs PATCH.** PUT sends the whole editable description, so every field is required and repeating the call
  changes nothing more. PATCH sends only what changes, and a field left out stays as it was.
- **POST is not idempotent.** Posting an order twice creates two orders. That is why checkout needs care
  (a later improvement is an idempotency key).
- **DELETE is a soft delete.** Old orders point at the product's variants, so the row must stay. Deleting twice
  is harmless, and `PATCH {"active":true}` brings the product back.
- **Stock is set as an exact number.** "Set stock to 20" is idempotent, while "add 5" would not be.
  Selling uses a different path (`reduceStock` inside the order transaction).
- **Order status is a state machine.** `PLACED -> PAID -> SHIPPED -> DELIVERED`, and cancelling only before shipping
  (it returns the stock). The rules live in the `OrderStatus` enum. Repeating the same status is refused with 409.
- **Status codes.** 201 created, 204 done with nothing to return, 400 the request is wrong, 402 payment declined,
  404 not found, 409 the request is fine but conflicts with the current state (duplicate SKU, not enough stock,
  invalid status change).
- **Nested paths.** `/products/{pid}/variants/{vid}` only finds a variant that belongs to that product,
  so one product cannot edit another product's variants.

- **Pagination.** A list can be huge, so it is returned one page at a time (`page`, `pageSize`, default 20, maximum 100).
  The answer says how many items and pages exist in total. Only whitelisted fields can be used for `sort`.
- **One error format.** Every error is a `ProblemDetail` (RFC 9457, `application/problem+json`). A client has one shape to handle.
  Wrong method, malformed JSON and unknown URLs are 405, 400 and 404, never 500.
- **API documentation.** Swagger UI at `/swagger-ui.html` and the OpenAPI document at `/v3/api-docs` are generated from the controllers and DTOs.

## Known gaps (for the Spring Security step)
- There are no roles yet, so anyone can call the admin endpoints.
- `GET /orders?customerEmail=` trusts the email in the URL. With JWT it becomes "my orders", taken from the token.

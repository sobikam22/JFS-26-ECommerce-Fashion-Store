# Manual API tests (Postman)

Base URL: `http://localhost:8080`. For a clean run use a fresh database (`DROP DATABASE fashion_store_dev;`) and start the app.
Header for every POST, PUT and PATCH: `Content-Type: application/json`.
Ids below assume a fresh database.

## 1. Categories and products

| # | Request | Body | Expect |
|---|---|---|---|
| 1 | `POST /api/v1/categories` | `{"name":"Men"}` | 201, id 1 |
| 2 | `POST /api/v1/categories` | `{"name":"Shirts","parentId":1}` | 201, id 2 |
| 3 | `POST /api/v1/categories` | `{"name":"Formal Wear","parentId":1}` | 201, id 3 |
| 4 | `POST /api/v1/products` | `{"name":"Slim Fit Cotton Shirt","description":"Cotton shirt","categoryId":2,"variants":[{"sku":"SH-001-M-BLU","size":"M","colour":"Blue","price":1099.00,"stockQty":10},{"sku":"SH-001-L-BLU","size":"L","colour":"Blue","price":1099.00,"stockQty":5}]}` | 201, variant ids 1 and 2 |
| 5 | `POST /api/v1/products` | same size/colour twice in `variants` | 409 |

## 2. REST verbs: PUT, PATCH, DELETE

| # | Request | Body | Expect |
|---|---|---|---|
| 6 | `PUT /api/v1/products/1` | `{"name":"Formal Cotton Shirt","description":"Crisp cotton","categoryId":3}` | 200, new name, `categoryName` "Formal Wear" |
| 7 | `PUT /api/v1/products/1` | `{"name":"","categoryId":3}` | 400, message for `name` |
| 8 | `PATCH /api/v1/products/1` | `{"description":"Soft cotton"}` | 200, only the description changed |
| 9 | `PUT /api/v1/products/1/variants/1` | `{"size":"M","colour":"Navy","price":1199.00}` | 200, SKU and stock unchanged |
| 10 | `PUT /api/v1/products/1/variants/1` | `{"size":"L","colour":"Blue","price":1.00}` | 409 (variant 2 is already L/Blue) |
| 11 | `PATCH /api/v1/products/1/variants/2/stock` | `{"stockQty":20}` | 200, `stockQty` 20 (send it twice: same result) |
| 12 | `PATCH /api/v1/products/1/variants/2/stock` | `{"stockQty":-1}` | 400 |

## 3. Orders and the status flow

Order body: `{"customerEmail":"asha@example.com","shippingAddress":"12 Gandhi Road","shippingMethod":"STANDARD","paymentMethod":"CARD","orderItems":[{"variantId":1,"quantity":N}]}`

| # | Request | Expect |
|---|---|---|
| 13 | order, variant 1, quantity 1 | 201. Price is now 1199.00, so fee 99.00, total **1298.00**, status `PAID`. Variant 1 stock 9 |
| 14 | `PATCH /api/v1/orders/1/status` `{"status":"SHIPPED"}` | 200, `SHIPPED` |
| 15 | `PATCH /api/v1/orders/1/status` `{"status":"CANCELLED"}` | **409** (cannot cancel a shipped order) |
| 16 | `PATCH /api/v1/orders/1/status` `{"status":"DELIVERED"}` | 200, `deliveredAt` is filled in |
| 17 | `PATCH /api/v1/orders/1/status` `{"status":"SHIPPED"}` | **409** (cannot go backwards) |
| 18 | `PATCH /api/v1/orders/1/status` `{"status":"teleported"}` | 400, lists the allowed values |
| 19 | order for **asha**, variant 1, quantity 2, payment `UPI` | 201, subtotal 2398.00 so shipping **0**, total 2398.00. Variant 1 stock 7 |
| 20 | `PATCH /api/v1/orders/2/status` `{"status":"CANCELLED"}` | 200. Then `GET /api/v1/products/1`: variant 1 stock is back to **9** |
| 21 | `GET /api/v1/orders?customerEmail=asha@example.com` | 200, both orders |
| 22 | `PATCH /api/v1/orders/999/status` `{"status":"SHIPPED"}` | 404 |

## 4. Soft delete and visibility

| # | Request | Expect |
|---|---|---|
| 23 | `DELETE /api/v1/products/1` | **204**, no body. Send it again: still 204 |
| 24 | `GET /api/v1/products/1` | **404** (hidden from customers) |
| 25 | `GET /api/v1/products` and `GET /api/v1/products?name=cotton` | `content` is an empty list and `totalElements` is 0 |
| 26 | order for variant 1 | **400**, "Product is no longer available" |
| 27 | `PATCH /api/v1/products/1` `{"active":true}` | 200, `active` true. `GET /api/v1/products/1` works again |

## 5. Earlier checks (still valid)

Rows for payment decline (402), unknown shipping or payment method (400), stock too low (409) and the bestsellers report
(`GET /api/v1/reports/bestsellers?limit=5`) from the previous step still apply.
After any failed order, the stock must be unchanged.

## 6. Search, filters, paging and sorting (the list endpoint)

`GET /api/v1/products` returns a **page**: `{ "content": [...], "page": 0, "pageSize": 20, "totalElements": 3, "totalPages": 1 }`.
Every parameter is optional and they can be combined: `categoryId`, `name`, `size`, `colour`, `minPrice`, `maxPrice`, `page` (starts at 0),
`pageSize` (default 20, maximum 100), `sort` (`name,asc` or `createdAt,desc`).

| # | Request | Expect |
|---|---|---|
| 28 | `GET /api/v1/products` | 200, first page of up to 20 products, with `totalElements` and `totalPages` |
| 29 | `GET /api/v1/products?size=M&colour=Blue` | only products that have an M / Blue variant |
| 30 | `GET /api/v1/products?minPrice=1000&maxPrice=1500&sort=name,desc` | products with a variant in that price range, Z to A |
| 31 | `GET /api/v1/products?categoryId=2&name=shirt&pageSize=5&page=1` | the second page of 5 |
| 32 | `GET /api/v1/products?pageSize=101` | **400**, "pageSize must be between 1 and 100" |
| 33 | `GET /api/v1/products?minPrice=900&maxPrice=100` | 400 |
| 34 | `GET /api/v1/products?sort=price,asc` | 400, lists the allowed sort fields |

## 7. One error format (ProblemDetail)

Every error is `application/problem+json` with `type`, `title`, `status`, `detail`, `instance` and a `timestamp`. For example:

```
{ "type": "about:blank", "title": "Resource not found", "status": 404,
  "detail": "Product not found with ID: 99", "instance": "/api/v1/products/99", "timestamp": "..." }
```

| # | Request | Expect |
|---|---|---|
| 35 | `POST /api/v1/products` with `{"name":"","categoryId":2,"variants":[]}` | 400, title "Validation failed", and an `errors` object with one message per field |
| 36 | `POST /api/v1/products` with the body `{ not json` | 400 "Malformed request" (this used to be a 500) |
| 37 | `GET /api/v1/products/abc` | 400 "Invalid parameter" |
| 38 | `GET /api/v1/nothing-here` | 404 |
| 39 | `DELETE /api/v1/orders` | 405 |

## 8. Swagger / OpenAPI

With the application running, open **http://localhost:8080/swagger-ui.html** (it redirects to the Swagger page). Every endpoint is listed.
Expand one, click **Try it out**, fill in the body, and click **Execute**. The raw specification is at **http://localhost:8080/v3/api-docs**.

## 9. Profiles (optional)

`.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"` starts with `application-prod.yaml` on top of `application.yaml`:
SQL logging off, log level WARN, and `ddl-auto: validate` (Hibernate only checks the tables, it never changes them).

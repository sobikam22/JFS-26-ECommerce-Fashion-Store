# Manual API tests (Postman)

Base URL: `http://localhost:8080`. Run in order on a fresh database (`DROP DATABASE fashion_store_dev;` then start the app).
Header for every POST: `Content-Type: application/json`.

## Catalogue

| # | Request | Body | Expect |
|---|---|---|---|
| 1 | `POST /api/v1/categories` | `{"name":"Men"}` | 201, `id` 1 |
| 2 | `POST /api/v1/categories` | `{"name":"Shirts","parentId":1}` | 201 |
| 3 | `POST /api/v1/categories` | `{"name":"Men"}` | 409 (duplicate) |
| 4 | `POST /api/v1/products` | `{"name":"Slim Fit Cotton Shirt","description":"Cotton shirt","categoryId":2,"variants":[{"sku":"SH-001-M-BLU","size":"M","colour":"Blue","price":1099.00,"stockQty":10},{"sku":"SH-001-L-BLU","size":"L","colour":"Blue","price":1099.00,"stockQty":5}]}` | 201, variants with ids 1 and 2 |
| 5 | `POST /api/v1/products` | same body as 4 | 409 (SKU exists) |
| 6 | `POST /api/v1/products` | `{"name":"","categoryId":2,"variants":[]}` | 400 with field messages |
| 7 | `GET /api/v1/products/1` | | 200, product with variants |
| 8 | `GET /api/v1/products?categoryId=2` | | 200, list of 1 |
| 9 | `GET /api/v1/products/search?name=slim` | | 200, list of 1 |

## Orders: shipping strategy + payment adapter

Order body: `{"customerEmail":"asha@example.com","shippingAddress":"12 Gandhi Road","shippingMethod":"...","paymentMethod":"...","orderItems":[{"variantId":1,"quantity":N}]}`

| # | What to send | Expect |
|---|---|---|
| 10 | variant 1, quantity 1, shipping `STANDARD`, payment `CARD` | 201. Subtotal 1099.00, `shippingFee` 99.00, total **1198.00**, status `PAID`, reference `CARD-...` |
| 11 | variant 1, quantity 2, no `shippingMethod`, payment `UPI` | 201. Subtotal 2198.00 is above 1999, so `shippingFee` **0**, total 2198.00, `shippingMethod` `STANDARD`, reference `UPI-...` |
| 12 | variant 1, quantity 1, shipping `express`, payment `card` | 201. `shippingFee` 199.00 (lower-case works) |
| 13 | `GET /api/v1/products/1` | variant 1 `stockQty` is 10 - 1 - 2 - 1 = **6** |
| 14 | quantity 999 | 409, stock message |
| 15 | `shippingMethod` `drone` | 400, message lists EXPRESS and STANDARD |
| 16 | `paymentMethod` `bitcoin`, or missing | 400 |
| 17 | variants with a price above 100000 in total (create one, order 2) | **402**, "Card declined" |
| 18 | `GET /api/v1/products/1` and the expensive product | stock unchanged after rows 14 to 17 (rollback works) |
| 19 | `customerEmail` `abc` | 400 |

## Reports (streams)

| # | Request | Expect |
|---|---|---|
| 20 | `GET /api/v1/reports/bestsellers?limit=5` | 200. Products by units sold, with revenue. Cancelled orders are not counted |
| 21 | `GET /api/v1/reports/bestsellers?limit=0` | 400 |

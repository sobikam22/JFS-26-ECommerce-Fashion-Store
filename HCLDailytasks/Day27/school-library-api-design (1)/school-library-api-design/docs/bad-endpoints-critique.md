# Critique of 10 Badly Designed Endpoints

| # | Bad endpoint | What's wrong | Fixed version |
|---|---|---|---|
| 1 | `GET /deleteBook?id=5` | GET must be safe and idempotent. Browsers, crawlers and link prefetchers can trigger it and delete data. The verb is in the URL, and the ID is a query param instead of part of the resource path. | `DELETE /v1/books/5` → `204`; `409` if copies are on loan; `404` if missing |
| 2 | `POST /getAllBooks` | A read-only operation uses POST, so it isn't cacheable or bookmarkable. "get" is a verb, and "All" is implied by the collection. | `GET /v1/books` → `200` |
| 3 | `POST /books/add` returns `200 {"success": false, "msg": "ISBN exists"}` | Redundant verb in the URL, and failure is hidden behind 200, so clients and monitoring can't detect errors. Nothing tells the client where the new resource lives. | `POST /v1/books` → `201` + `Location: /v1/books/57`; duplicate → `409` with an error body |
| 4 | `GET /checkoutBook?bookId=5&memberId=9` | Changes state via GET. Uses the title ID where a physical copy is what gets lent. A checkout has a lifecycle (due date, return), so it should be a resource. | `POST /v1/loans` body `{"copyId":88,"memberId":9}` → `201`; `409` if copy already out |
| 5 | `PUT /members/9` with body `{"phone":"98400..."}` | PUT means replace the whole resource, so this would wipe name, grade and email (or behave inconsistently). Partial updates belong to PATCH. | `PATCH /v1/members/9` body `{"phone":"98400..."}` → `200` with the updated member |
| 6 | `GET /members/9/getFines` | Verb inside a nested path. "Fines" is already a noun and a sub-collection. | `GET /v1/members/9/fines?status=unpaid` → `200` |
| 7 | `POST /returnBook` returns `200 {"error":"loan not found"}` | Verb URL, no identifier in the path, and the error is hidden in a 200. Returning is a state change on a specific loan. | `PATCH /v1/loans/301` body `{"status":"returned"}` → `200`; unknown loan → `404`; already returned → `409` |
| 8 | `GET /books?title=Dune&apiKey=abc123` | Secrets in the URL leak into server logs, browser history and Referer headers. | `GET /v1/books?q=Dune` with header `Authorization: Bearer <token>` |
| 9 | `DELETE /members/9` → `200`, hard-deletes the row even with open loans and unpaid fines | Destroys history and orphans loans and fines. Doesn't enforce business rules. | Deactivate: `PATCH /v1/members/9 {"status":"inactive"}`. If DELETE is kept: `409` while loans or fines are open, otherwise `204` with soft delete |
| 10 | `GET /books` returns all 50,000 rows | Slow, heavy on bandwidth and memory, no filters, no paging metadata. | `GET /v1/books?q=&category=&page=2&per_page=25` → `200` `{ "data": [...], "page": 2, "per_page": 25, "total": 50000 }`, plus `Link` headers for next/prev |

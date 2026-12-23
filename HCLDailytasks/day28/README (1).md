# Books API

A small REST API for managing books, built with Node.js + Express. Data is stored **in memory** (it resets when the server restarts). A Postman collection with automated tests is included.

## Quick start

```bash
npm install
npm start          # http://localhost:3000
npm test           # runs the Postman collection headlessly with Newman
```

## Endpoints

| Method | Path | Success | Notes |
|--------|------|---------|-------|
| POST   | `/api/books` | **201** + `Location: /api/books/:id` | Body: `title`*, `author`*, `year`, `isbn`, `genre` |
| GET    | `/api/books` | 200 | List + search (see below) |
| GET    | `/api/books/:id` | 200 | 404 if missing |
| PUT    | `/api/books/:id` | 200 | Full replace (`title`, `author` required) |
| PATCH  | `/api/books/:id` | 200 | Partial update (at least one field) |
| DELETE | `/api/books/:id` | **204** (no body) | 404 if missing |
| GET    | `/health` | 200 | Health check |

### Search / query params (`GET /api/books`)

| Param | Description |
|-------|-------------|
| `q` | Free-text match on title, author, genre, ISBN (case-insensitive) |
| `title`, `author` | Case-insensitive partial match |
| `genre` | Case-insensitive exact match |
| `isbn` | Exact match |
| `year`, `minYear`, `maxYear` | Exact year / inclusive range |
| `sort` | `title`, `author`, `year`, `createdAt` (default) |
| `order` | `asc` (default) or `desc` |
| `page`, `limit` | Pagination (defaults 1 / 10, max limit 100) |

Response: `{ "data": [...], "meta": { "total", "page", "limit", "totalPages" } }` plus an `X-Total-Count` header.

Errors: `{ "error": { "status": 400, "message": "Validation failed", "details": [...] } }`

### Example

```bash
curl -i -X POST localhost:3000/api/books -H 'Content-Type: application/json' \
  -d '{"title":"Dune","author":"Frank Herbert","year":1965,"genre":"Science Fiction"}'
# HTTP/1.1 201 Created
# Location: /api/books/<uuid>

curl "localhost:3000/api/books?genre=science fiction&minYear=1960&sort=year&order=desc"
```

## Testing with Postman

1. Start the API: `npm start`
2. In Postman: **Import** → `postman/Books-API.postman_collection.json` and `postman/Books-API.local.postman_environment.json`
3. Select the **Books API - Local** environment.
4. Right-click the collection → **Run collection** (runs in order; IDs are passed via collection variables).

Coverage: 31 requests / 82 assertions — 201 + `Location`, 204 empty body, 400 validation, 404s, search filters, sorting, pagination.

CLI alternative: `npm test` (starts the app on a random port and runs Newman). A GitHub Actions workflow (`.github/workflows/ci.yml`) runs the same on every push/PR.

## Project structure

```
books-api/
├── src/            app.js, server.js, store.js, validate.js, routes/books.js
├── postman/        collection + local environment
├── scripts/        run-postman.js (Newman runner)
└── .github/workflows/ci.yml
```

# Day 29: RESTful API Development, Part 2

**Topics:** content negotiation (`Accept`, JSON/XML, `produces`/`consumes`), request mapping in depth,
`PATCH` for partial updates, nested resources, API versioning options.

**Task (from the schedule):** extend the Books API to support JSON and XML via the `Accept` header, add `PATCH`
for partial update, and add the nested resource `/authors/{id}/books`.

**Project task:** complete the endpoints of the first domain module, including a `PATCH` and a nested resource
(see "Applied to the Fashion Store project" below).

## What I learned

### 1. Content negotiation: one URL, many formats
The client says what it wants, and the server answers in that format.

| Header | Sent by | Meaning | If it cannot be satisfied |
|---|---|---|---|
| `Accept: application/xml` | client | "send me the **response** as XML" | **406 Not Acceptable** |
| `Content-Type: application/xml` | client | "my **request body** is XML" | **415 Unsupported Media Type** |

In Spring:
```java
@RequestMapping(value = "/api/v1/books",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})   // what I can SEND
...
@PatchMapping(value = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}) // what I can READ
```
- JSON works out of the box (Jackson). **XML needs one extra dependency.** Spring Boot 4 uses Jackson 3, so it is
  `tools.jackson.dataformat:jackson-dataformat-xml` (on Spring Boot 3.x it is `com.fasterxml.jackson.dataformat`).
  The version is managed by Spring Boot.
- JSON is listed first, so it is the default when the client sends no `Accept` header or `*/*`.
- `@JsonRootName("book")` on the response record names the XML root element (`<book>...</book>`).

### 2. PATCH versus PUT

| | PUT | PATCH |
|---|---|---|
| Meaning | **Replace** the whole resource | **Change part** of the resource |
| Body | All fields required | Only the fields that change |
| Missing field | Overwritten / invalid | **Left unchanged** |
| Idempotent | Yes | Usually yes |
| My DTO | `BookRequest` (all fields) | `BookPatchRequest` (all fields optional) |

How my PATCH works: a field that is `null` means "the client did not send it", so I skip it:
```java
if (request.title() != null) book.setTitle(request.title());
if (request.price() != null) book.setPrice(request.price());
```
Limit: with this approach a client cannot set a field to `null` on purpose. The standard that solves that is
JSON Merge Patch (RFC 7396, `application/merge-patch+json`).

### 3. Nested resources
A book belongs to an author, so the URL shows the relationship:
```
GET  /api/v1/authors/1/books     all books of author 1
POST /api/v1/authors/1/books     create a book that belongs to author 1 (author id comes from the URL)
```
Rules I followed: nest only **one level** deep, keep `/books/{id}` available for direct access, and return **404** if the
parent (author) does not exist.

### 4. API versioning options

| Option | Example | Notes |
|---|---|---|
| **URI path** (I used this) | `/api/v1/books` | Simple, visible, easy to test in a browser |
| Request header | `X-API-Version: 2` | Clean URLs, harder to test |
| Media type | `Accept: application/vnd.books.v2+json` | "Purest" REST, most complex |
| Query parameter | `/books?version=2` | Easy, but mixes versioning with filtering |

## What I built (folder `books-api`)

| Method | URL | Purpose |
|---|---|---|
| GET | `/api/v1/authors`, `/api/v1/authors/{id}` | Read authors (JSON or XML) |
| POST | `/api/v1/authors` | Create an author (JSON or XML body) |
| **GET** | **`/api/v1/authors/{authorId}/books`** | **Nested: books of one author** |
| **POST** | **`/api/v1/authors/{authorId}/books`** | **Nested: add a book to an author** |
| GET | `/api/v1/books`, `/api/v1/books/{id}` | Read books (JSON or XML via `Accept`) |
| PUT | `/api/v1/books/{id}` | Replace a book |
| **PATCH** | **`/api/v1/books/{id}`** | **Partial update** |
| DELETE | `/api/v1/books/{id}` | Delete (204) |

Stack: Java 21, Spring Boot 4.1.1, Spring Data JPA, H2 in-memory database (nothing to install).
Three books and two authors are loaded at startup by `DataLoader`.

```
books-api/
 ├── pom.xml                          (includes the XML dependency)
 ├── requests.http                    (IntelliJ HTTP client)
 └── src/main
      ├── java/com/hcl/books
      │    ├── BooksApiApplication.java
      │    ├── entity/      Author, Book (ManyToOne to Author)
      │    ├── repository/  AuthorRepository, BookRepository (findByAuthorId)
      │    ├── dto/         BookRequest (PUT/POST), BookPatchRequest (PATCH), responses (records)
      │    ├── service/     AuthorService, BookService (replace vs patch, nested methods)
      │    ├── controller/  AuthorController (nested URLs), BookController (PUT/PATCH/DELETE)
      │    ├── exception/   ResourceNotFoundException, GlobalExceptionHandler
      │    └── config/      DataLoader
      └── resources/application.properties
```

## How to run
1. Open the `books-api` folder in IntelliJ (File > Open > select `pom.xml`) and wait for Maven.
2. Set the SDK to Java 21 (File > Project Structure).
3. Run `BooksApiApplication`. You should see `Started BooksApiApplication`.
4. Import `books-api.postman_collection.json` into Postman and run the collection folder by folder,
   or use `requests.http` in IntelliJ.

## How to test (what proves each feature)

| # | Request | Expected result |
|---|---|---|
| 1 | `GET /api/v1/books/1` with `Accept: application/json` | `200`, `Content-Type: application/json` |
| 2 | Same URL with `Accept: application/xml` | `200`, `Content-Type: application/xml`, body starts with `<book>` |
| 3 | Same URL with **no** `Accept` header | JSON (the default) |
| 4 | Same URL with `Accept: text/csv` | `406 Not Acceptable` |
| 5 | `POST /api/v1/authors` with `Content-Type: application/xml` | `201 Created` |
| 6 | `POST /api/v1/authors` with `Content-Type: text/plain` | `415 Unsupported Media Type` |
| 7 | `PATCH /api/v1/books/2` body `{ "price": 999.50 }` | `200`; **only price changed**, title/isbn/pages unchanged |
| 8 | `PATCH /api/v1/books/2` body `{ "title": "New title" }` | `200`; title changed, price still 999.50 |
| 9 | `PUT /api/v1/books/2` with all fields | `200`; every field replaced |
| 10 | `GET /api/v1/authors/1/books` | `200`; a list where every `authorId` is 1 |
| 11 | `POST /api/v1/authors/2/books` | `201`; the new book has `authorId` 2 |
| 12 | `GET /api/v1/authors/999/books` | `404` |

**Verification (from the schedule):** *PATCH is partial* (tests 7 and 8), and *content negotiation works* (tests 1 to 4).

If the XML request returns `406`, the XML dependency is missing or Maven was not reloaded.

## Applied to the Fashion Store project

The first domain module (products) already has both kinds of endpoint:

| Requirement | Already in `ProductController` |
|---|---|
| PATCH | `PATCH /api/v1/products/{id}` (partial product update) and `PATCH /api/v1/orders/{id}/status` |
| Nested resource | `POST /api/v1/products/{id}/variants`, `PUT /api/v1/products/{productId}/variants/{variantId}`, `PATCH .../variants/{variantId}/stock` |

One endpoint is missing to make the nested resource complete: **listing the variants of a product**. Add this to
`ProductController` (`ProductResponseDTO` already contains `variants`, and `getProductById` already returns 404 for an
unknown or inactive product):
```java
// GET /api/v1/products/{id}/variants
@GetMapping("/{id}/variants")
public ResponseEntity<List<VariantResponseDTO>> listVariants(@PathVariable Long id) {
    return ResponseEntity.ok(productService.getProductById(id).variants());
}
```
Add `import java.util.List;` if it is not there, then test `GET /api/v1/products/1/variants` and `GET /api/v1/products/999/variants` (404).

## Key points to remember
- `Accept` = what I want back. `Content-Type` = what I am sending. 406 and 415 are the two matching errors.
- PUT replaces everything. PATCH changes only what is sent, so every PATCH field is optional.
- A nested URL shows ownership (`/authors/1/books`); validate the parent first and return 404 if it is missing.
- Versioning in the URL (`/api/v1`) is the simplest option, and it lets v2 exist side by side.

## Screenshots to add (folder `output/`)
`01-json.png`, `02-xml.png`, `03-406.png`, `04-patch-price-only.png`, `05-put-full.png`, `06-nested-get.png`,
`07-nested-post.png`, `08-postman-collection-run.png`

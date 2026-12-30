# Day 33: Spring Data JPA, Part 2

**Topics:** entity relationships (`@OneToMany`, `@ManyToOne`, `@ManyToMany`, owning side, cascade, fetch types), the N+1 problem and
fetch joins, `Pageable`/`Page`/`Sort`, `@Transactional` propagation and rollback rules, optimistic locking with `@Version`.
**Task:** Author and Book relationships, a paginated and sorted listing, fix an N+1 with a fetch join, a transactional "borrow" that
rolls back on failure, and a `@Version` conflict demo.
**Project task:** add relationships, pagination/sorting and `@Transactional` to the concurrency-sensitive flow of my project (`@Version` or a DB constraint).
**Verification:** no N+1 in the main list; rollback proven.

## What I learned

### Relationships
| Annotation | Meaning | In this lab |
|---|---|---|
| `@ManyToOne` + `@JoinColumn` | The **owning side**: this table holds the foreign key | `Book.author` (`author_id`), `Loan.member`, `Loan.book` |
| `@OneToMany(mappedBy = "author")` | The **inverse side**: no column of its own, it just mirrors the owner | `Author.books` |
| `@ManyToMany` + `@JoinTable` | Two tables linked by a third (join) table. The class with `@JoinTable` owns it | `Book.tags` with table `book_tag(book_id, tag_id)` |
| `cascade` | Copies an operation (`PERSIST`, `REMOVE`, `ALL`) from parent to child | None on purpose: deleting an author must not delete books. (In the Fashion Store, `Order -> OrderItem` uses `ALL` because items cannot exist without their order.) |
| `fetch = LAZY` / `EAGER` | Load the related data only when used / always immediately | Everything is `LAZY`. `EAGER` is the default for `@ManyToOne` and causes surprise queries |

`mappedBy` is always on the side that does **not** have the foreign key. A many-to-many with its own data (dates, status) becomes an entity: that is `Loan`.

### The N+1 problem and its fix
Loading 12 books with `findAll()` is **1 query**. Touching `book.getAuthor().getName()` for each book then runs **one extra query per author**: 1 + N.
```java
// BAD (listWithNPlusOneProblem): 1 + one query per author (+ tags)
bookRepository.findAll()

// GOOD (findAllWithAuthor): the book and its author in ONE query, sorted and paged by the Pageable
@Query(value = "select b from Book b join fetch b.author", countQuery = "select count(b) from Book b")
Page<Book> findAllWithAuthor(Pageable pageable);
```
- A **collection** (`tags`) must not be join-fetched together with paging: Hibernate would load everything and page in memory. Use `@BatchSize(size = 50)` instead, which loads the tags of 50 books with one query.
- Other tools: `@EntityGraph`, `spring.jpa.properties.hibernate.default_batch_fetch_size`, DTO projections.
- **Proof:** `QueryCountIntegrationTest` counts the SQL statements Hibernate sends: the N+1 list needs more than 6, the page query at most 3.

### Pagination and sorting
- `Pageable` = page number + page size + sort. `Page<T>` = the content plus `totalElements` and `totalPages`.
- URL: `/books/page?page=0&size=10&sort=price,desc`. Defaults: size 20, maximum 100 (`spring.data.web.pageable.*`).
- Sorting is limited to a safe list (`id`, `title`, `price`, `pages`, `isbn`): anything else returns 400.
- I return my own `PageResponse` record instead of Spring's `Page`, so the JSON shape is stable.

### `@Transactional`
**Rollback rules**
| What is thrown | Rolls back? |
|---|---|
| `RuntimeException` (unchecked) or `Error` | **Yes**, automatically |
| Checked exception (`IOException`, `Exception`) | **No**, unless `@Transactional(rollbackFor = Exception.class)` |
| Exception caught inside the method and not re-thrown | No (Spring never sees it) |

All my business exceptions extend `RuntimeException`, so a failure anywhere in `borrow` undoes everything.

**Propagation** (what happens when a transactional method calls another one)
| Type | Meaning |
|---|---|
| `REQUIRED` (default) | Join the current transaction, or start one |
| `REQUIRES_NEW` | Always start a new one; the outer one is suspended (e.g. write an audit log that must survive a rollback) |
| `SUPPORTS` / `NOT_SUPPORTED` | Use one if it exists / run without one |
| `MANDATORY` / `NEVER` | Must have one / must not have one |
| `NESTED` | A savepoint inside the current transaction |

Other points: `readOnly = true` for queries; `@Transactional` works through a proxy, so a method calling another method of the **same class** does not get a new transaction; keep transactions short (no remote calls inside if possible).

### Optimistic locking (`@Version`)
`@Version private Long version;` makes Hibernate run `UPDATE book SET ..., version = 1 WHERE id = ? AND version = 0`.
If someone else already changed the row, **0 rows match** and Hibernate throws `ObjectOptimisticLockingFailureException`, which my
handler turns into **409 Conflict** (the client retries). No locks are held while the user thinks, so it scales well. The alternative,
pessimistic locking (`SELECT ... FOR UPDATE`), blocks other transactions and is for very contested rows.

## What I built (`books-api`, extends Day 32)
- Entities: `Author` (1:N `books`), `Book` (`availableCopies`, `@Version`, N:M `tags`), `Tag`, `Member`, `Loan`.
- Flyway migrations `V4` (copies, version, `CHECK available_copies >= 0`), `V5` (tag, book_tag, member, loan), `V6` (seed). V1 to V3 are untouched.
- `GET /api/v1/books/page`: paginated, sorted list (fetch join). `GET /api/v1/books/demo/n-plus-one`: the same list with the N+1 problem (demo only).
- `POST /api/v1/loans`: **borrow** (`@Transactional`): check the member's limit (3), take a copy, save the loan, send the receipt.
- `POST /api/v1/loans/{id}/return`, `POST /api/v1/members`, `GET /api/v1/members/{id}/loans` (nested).
- Handler: `ConcurrencyFailureException` to 409, loan rule violations to 409, failed receipt to 503.

## How to run
1. MySQL running, password in `application.properties` (or `DB_PASSWORD`). Delete the old database first if you ran Day 32: `DROP DATABASE booksdb;`
2. Run `BooksApiApplication`. The console shows Flyway applying V1 to V6.
3. Use `requests.http`.
4. Run the tests: `.\mvnw.cmd clean test` (they use H2, no MySQL needed).

## The demos and what they prove
| Demo | How | Proof |
|---|---|---|
| **No N+1** | Run `/books/demo/n-plus-one`, count the `select` lines in the console, then `/books/page` | Page: about 3 statements. Test: `QueryCountIntegrationTest` |
| **Rollback** | `POST /loans` for member 3 (`blocked@blocked.test`) | `503`, then `GET /books/page` shows 3 copies and `/members/3/loans` is empty. Test: `borrow_whenTheReceiptFails_rollsBackEverything` |
| **Business rules** | 4th book for one member, or a book with 0 copies | `409`. Tests: `borrow_whenTheMemberHasThreeBooks...`, `borrow_whenNoCopiesLeft...` |
| **`@Version` conflict** | `version_rejectsAStaleUpdate`: two readers load version 0, the first saves, the second is rejected | `ObjectOptimisticLockingFailureException` |
| **Concurrency** | `twoMembersBorrowingTheLastCopy_exactlyOneSucceeds`: two threads borrow the last copy | One `201`, one `409`, copies = 0 |

## Applied to the Fashion Store project
The concurrency-sensitive flow is **checkout**. It already has the three protections this day teaches:
- `@Transactional` on `OrderService.createOrder`: stock, shipping, payment and order are saved together or not at all.
- `@Version` on `Variant` (optimistic locking, 409) and a database `CHECK (stock_qty >= 0)`.
- Pagination and sorting on the product list (`default_batch_fetch_size: 50` keeps it free of N+1).
Rollback is proven by `OrderServiceTest.createOrder_whenPaymentDeclined...` and by `ShopFlowIntegrationTest.checkout_whenPaymentIsDeclined...` (stock restored, no order saved).
To prove "no N+1" for the product list, copy the idea of `QueryCountIntegrationTest` (Hibernate statistics, assert a fixed statement count).

## Key points to remember
- The side with the foreign key is the owning side; `mappedBy` goes on the other side.
- Default to `LAZY`, and fix N+1 with a fetch join (single-valued relations) or `@BatchSize` (collections).
- Unchecked exceptions roll back; checked ones do not unless you say so.
- `@Version` turns a silent lost update into a visible 409.

## Deliverables to add
`output/` screenshots: `page-sorted.png`, `n-plus-one-sql.png`, `page-sql.png`, `rollback-503.png`, `copies-unchanged.png`, `tests-green.png`.
The service code (`LoanService.java`) and the rollback demo are the schedule's deliverable.

# Day 32: Spring Data JPA, Part 1

**Topics:** entities, `@Id`/`@GeneratedValue`, column mapping, `JpaRepository`, derived query methods, `@Query`
(JPQL and native), `ddl-auto` vs migrations (Flyway).
**Task:** connect the Books API to MySQL with an entity, a repository, derived queries, a `@Query`, and a Flyway migration for the schema.
**Project task:** replace in-memory storage with JPA entities, repositories and Flyway migrations, using the SQL schema.
**Verification:** data persists across restarts.

## What I learned

### Entity mapping
| Annotation | Meaning |
|---|---|
| `@Entity`, `@Table(name)` | The class is a database table |
| `@Id` | Primary key |
| `@GeneratedValue(IDENTITY)` | MySQL `AUTO_INCREMENT` |
| `@Column(nullable, length, precision, scale, unique)` | Column rules (used when Hibernate creates the table and when it validates it) |
| `@ManyToOne(fetch = LAZY)` + `@JoinColumn` | Foreign key: many books point to one author |
| `@OneToMany(mappedBy, cascade)` | The other side of a relationship |

Naming: Spring turns `customerEmail` into the column `customer_email` automatically.

### JpaRepository
`interface BookRepository extends JpaRepository<Book, Long>` gives `save`, `findAll`, `findById`, `delete`, `count`, `existsById`, paging and sorting with no code.

### Derived query methods (the method name is the query)
| Method | SQL it becomes |
|---|---|
| `findByAuthorId(Long id)` | `WHERE author_id = ?` |
| `findByTitleContainingIgnoreCase(String t)` | `WHERE LOWER(title) LIKE LOWER('%t%')` |
| `findByAuthorNameContainingIgnoreCase(String n)` | joins `author`, `WHERE LOWER(author.name) LIKE ...` (follows `book.author.name`) |
| `findByPriceBetween(min, max)` | `WHERE price BETWEEN ? AND ?` |
| `existsByIsbn(String isbn)` | `SELECT COUNT(*) > 0 ... WHERE isbn = ?` |

Keywords: `Containing`, `IgnoreCase`, `Between`, `LessThan`, `GreaterThan`, `OrderBy...`, `And`, `Or`, `Not`, `IsNull`.
(The task's example `findByAuthorContainingIgnoreCase` assumes `author` is a text column. Here the author is a separate table, so the equivalent is `findByAuthorName...`.)

### `@Query`: JPQL vs native
```java
// JPQL: written against ENTITIES and FIELDS (Book, b.author.id), portable between databases
@Query("select b from Book b where b.author.id = :authorId and b.price <= :maxPrice order by b.price asc")
List<Book> findAffordableByAuthor(@Param("authorId") Long authorId, @Param("maxPrice") BigDecimal maxPrice);

// Native: real SQL against TABLES and COLUMNS, for anything JPQL cannot express
@Query(value = "select a.name as authorName, count(b.id) as bookCount from author a left join book b ... group by ...", nativeQuery = true)
List<AuthorBookCount> countBooksPerAuthor();     // interface projection: getAuthorName(), getBookCount()
```

### `ddl-auto` vs migrations (Flyway)
| `spring.jpa.hibernate.ddl-auto` | What Hibernate does | Use for |
|---|---|---|
| `create-drop` | creates tables at start, drops at stop | quick demos (Day 29 to 31 with H2) |
| `update` | adds missing tables/columns | early development only |
| `validate` | **only checks** that entities match the tables, changes nothing | production, together with Flyway |
| `none` | nothing | |

**Flyway** keeps the database schema in versioned SQL files in `src/main/resources/db/migration`:
- Names: `V1__create_author_and_book.sql`, `V2__add_indexes.sql`, `V3__seed_sample_data.sql` (`V` + version + `__` + description).
- At startup Flyway runs the files it has not run yet, in order, and records each one in the table `flyway_schema_history` with a checksum.
- **Never edit a migration that has already run** (the checksum would not match). Add a new `V4__...` file instead.
- Why: the schema is in Git, every developer and server gets the same database, and changes are repeatable and reviewable.

## What I built (`books-api`)
- Spring Boot 4.1.1 + Spring Data JPA + **MySQL** (`booksdb`), replacing H2 and the `DataLoader` class.
- Flyway (`spring-boot-starter-flyway` + `flyway-mysql`) with three migrations: schema (with PK, FK, UNIQUE, CHECK), indexes, seed data.
- `ddl-auto=validate`, so Hibernate checks the entities against the Flyway-created tables.
- `BookRepository`: 5 derived queries, 1 JPQL `@Query`, 1 native `@Query`.
- New endpoints: `GET /books/search?title=` or `?author=`, `GET /books/price-range?min=&max=`,
  `GET /books/affordable?authorId=&maxPrice=`, `GET /books/stats/by-author`.

## How to run
1. Start MySQL. Put your password in `application.properties` (or set the `DB_PASSWORD` environment variable).
2. Open `books-api` in IntelliJ and run `BooksApiApplication`. The database `booksdb` is created automatically.
3. In the console you should see Flyway applying `V1`, `V2`, `V3`.
4. Check MySQL:
   ```sql
   USE booksdb;
   SHOW TABLES;                                   -- author, book, flyway_schema_history
   SELECT version, description, success FROM flyway_schema_history;
   SELECT * FROM book;
   ```
5. Run `requests.http`.

## How to test
| # | Request | Expected |
|---|---|---|
| 1 | `GET /books` | 3 books from the Flyway seed |
| 2 | `GET /books/search?title=java` | Effective Java, Java Concurrency in Practice |
| 3 | `GET /books/search?author=bloch` | Joshua Bloch's two books |
| 4 | `GET /books/price-range?min=900&max=1100` | books priced 900 to 1100 |
| 5 | `GET /books/affordable?authorId=1&maxPrice=1000` | Effective Java only (899.00) |
| 6 | `GET /books/stats/by-author` | Joshua Bloch 2, Robert C. Martin 1 |
| 7 | `GET /books/price-range?min=2000&max=100` | 400 |
| 8 | **Persistence:** `POST` a book, stop the app, start it again, `GET /books` | the new book is still there |
| 9 | Restart again | Flyway reports the schema is up to date and does **not** re-run V1 to V3 |

**Verification:** data persists across restarts (tests 8 and 9).

## Applied to the Fashion Store project
The project already uses JPA entities and repositories. The missing piece is Flyway migrations built from the SQL schema.
`fashion-store-flyway/db/migration/` has two files that match your entities exactly (tables `category`, `product`, `variant`, `orders`, `order_item`):
`V1__create_schema.sql` and `V2__add_indexes.sql` (`idx_variant_filter`, `idx_orders_customer_date`).

1. **pom.xml:** add inside `<dependencies>`:
   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-flyway</artifactId>
   </dependency>
   <dependency>
       <groupId>org.flywaydb</groupId>
       <artifactId>flyway-mysql</artifactId>
   </dependency>
   ```
2. **Copy the two SQL files** to `Project/src/main/resources/db/migration/`.
3. **application.yaml:** change `ddl-auto: update` to `ddl-auto: validate` (the `prod` profile already uses `validate`).
4. **Reset the dev database** once, because Hibernate created it before and Flyway wants an empty one:
   ```sql
   DROP DATABASE fashion_store_dev;
   ```
5. Run the app. The console shows Flyway applying V1 and V2, then Hibernate validating.
   Check: `SELECT * FROM flyway_schema_history;`
6. If the app stops with a **schema-validation error**, it names the table or column that differs. Send me that message and I will fix the migration.
7. Run `.\mvnw.cmd clean test` (your tests use mocks, so they do not touch the database).
8. Your reference SQL (`database/fashion_schema.sql`, `seed.sql`) stays in the repo as the design document. The Flyway files are what the running app uses.

## Key points to remember
- Entities describe the tables in Java; migrations describe them in SQL. With `validate`, Hibernate proves the two agree.
- A derived query is read from the method name. Use `@Query` when the name would be too long or the query needs a join/aggregate.
- JPQL talks about classes and fields; native SQL talks about tables and columns.
- Flyway history is permanent: fix mistakes with a new version, never by editing an old file.

## Add to this folder (deliverables)
The migration scripts (already in `books-api/src/main/resources/db/migration/`) and the repository code (`BookRepository.java`) are the schedule's deliverable.
Add screenshots in `output/`: `flyway-history.png`, `tables.png`, `search-results.png`, `persist-after-restart.png`.

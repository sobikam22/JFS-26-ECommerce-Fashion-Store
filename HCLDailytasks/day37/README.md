# Daily Assignment: Secure Books API

Spring Boot 4.1 REST API secured with Spring Security (HTTP Basic), JPA and an in-memory H2 database.

## Task coverage
| Requirement | Where |
|---|---|
| Users stored in DB | `user/AppUser`, `security/DbUserDetailsService` |
| BCrypt passwords | `config/SecurityConfig` |
| Roles USER / ADMIN | `user/Role` |
| URL-based rules | `config/SecurityConfig` |
| `@PreAuthorize` rules | `book/BookController` |
| Custom 401 / 403 JSON | `security/RestSecurityHandlers` |

## Run
Needs JDK 17+ and Maven (or open `pom.xml` in IntelliJ).

    mvn test
    mvn spring-boot:run

The app starts on http://localhost:8080.

Demo accounts (local use only): `admin` / `admin123`, `user` / `user123`. Data resets on restart.

## Endpoints
| Method | URL | Access |
|---|---|---|
| POST | /api/auth/register | public |
| GET | /api/auth/me | logged in |
| GET | /api/books, /api/books/{id} | USER, ADMIN |
| POST, PUT, DELETE | /api/books | ADMIN |
| GET | /api/admin/users | ADMIN |

## Try it (bash or Git Bash)

    curl -i http://localhost:8080/api/books                      # 401
    curl -i -u user:user123 http://localhost:8080/api/books      # 200
    curl -i -u user:user123 -X POST http://localhost:8080/api/books \
      -H "Content-Type: application/json" -d '{"title":"DDD","author":"Eric Evans"}'   # 403
    curl -i -u admin:admin123 -X POST http://localhost:8080/api/books \
      -H "Content-Type: application/json" -d '{"title":"DDD","author":"Eric Evans"}'   # 201

## Sample 403 response

    {"timestamp":"...","status":403,"error":"Forbidden",
     "message":"You do not have permission to perform this action","path":"/api/books"}

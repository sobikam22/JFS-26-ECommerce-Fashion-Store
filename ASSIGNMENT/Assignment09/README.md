# Spring Boot Logging Demo

SLF4J logging with request IDs and sanitized output. Needs Java 21 and Maven.

## Run
    mvn spring-boot:run

## Try it (bash)
    curl -i -X POST localhost:8080/api/students -H "Content-Type: application/json" \
      -H "X-Request-ID: demo-req-0001" \
      -d '{"name":"Test","email":"test@example.com","password":"dummy-pass-123"}'

For a validation failure, send an invalid email and a short password.
For a service failure, set the name to `fail`.

## Log levels
| Event | Level | Reason |
|---|---|---|
| Application startup | INFO | Normal lifecycle event |
| Validation failure | WARN | Bad client input; the service is still healthy |
| Service failure | ERROR | The request failed and needs investigation |

## Log sanitization review
- Passwords, tokens, headers, request bodies and query strings are not logged by the application code.
- Names and email addresses are omitted; validation logs list field names only.
- Exception messages are omitted because they may contain user data.
- Startup info is disabled to hide the OS user name and folder path.
- Client request IDs are format-checked to prevent log injection.

## Submission
- [Sample sanitized log](docs/sample-sanitized-log.txt)
- [Monitoring checklist](docs/monitoring-checklist.md)

# Day 26 – REST Design Principles

## Overview

Day 27 focuses on REST API design principles and best practices used in Spring Boot backend development.

The objective was to understand how to design clean, consistent, and maintainable REST APIs for real-world applications.

## Topics Covered

- REST architecture
- Resources vs Actions
- HTTP methods: GET, POST, PUT, PATCH, DELETE
- REST resource naming conventions
- API versioning
- HTTP status codes
- Idempotency
- Safe and idempotent methods
- Statelessness
- JWT authentication
- HATEOAS awareness

## HTTP Methods

| Method | Purpose |
|---|---|
| GET | Retrieve resources |
| POST | Create resources |
| PUT | Replace resources |
| PATCH | Partially update resources |
| DELETE | Delete resources |

## HTTP Status Codes

| Code | Description |
|---|---|
| 200 | OK |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 422 | Unprocessable Content |
| 500 | Internal Server Error |

## Practical Work

### Project Used

JFS-57 Mentor–Mentee Learning Platform

### API Resources Designed

- Authentication
- Users
- Mentors
- Mentees
- Mentor Verification
- Skills
- Availability
- Sessions
- Courses
- Assessments
- Payments
- Certificates

### Sample REST Endpoints

```http
GET    /api/v1/mentors
POST   /api/v1/mentors
GET    /api/v1/mentors/10
PUT    /api/v1/mentors/10
PATCH  /api/v1/mentors/10
DELETE /api/v1/mentors/10
```

### API Design Review

Reviewed and corrected 10 poorly designed REST endpoints using:

- Proper HTTP methods
- Resource-based URLs
- Plural nouns
- Appropriate resource identifiers
- Correct API versioning

## Deliverables

1. `api-design.md` – Complete REST API design documentation.
2. `README.md` – Day 27 learning summary.

## Key Learnings

- HTTP methods define operations on resources.
- REST URLs should represent resources rather than actions.
- Appropriate HTTP status codes communicate request results.
- Idempotency helps make repeated requests predictable.
- Statelessness allows independent request processing.
- API versioning supports backward compatibility.
- JWT can provide authentication information with each protected request.


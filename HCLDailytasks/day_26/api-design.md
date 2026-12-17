# Day 26 – REST Design Principles

## 1. Introduction

REST stands for Representational State Transfer. It is an architectural style used to design APIs that allow applications to communicate through HTTP.

In the JFS-57 Mentor–Mentee Platform, REST APIs connect:

- React frontend
- Spring Boot backend
- MySQL database

Example:

```http
GET /api/v1/mentors
```

This endpoint retrieves all available mentors.

---

## 2. REST Design Principles

### 2.1 Resources vs Actions

A resource represents an entity or object in an application.

Examples:
- Users
- Mentors
- Mentees
- Sessions
- Courses
- Payments

REST URLs should use nouns instead of verbs.

| Bad URL | Good URL |
|---|---|
| /getMentors | /mentors |
| /createMentor | /mentors |
| /deleteBook?id=5 | /books/5 |
| /getAllSessions | /sessions |
| /updateStudent/5 | /students/5 |

**Important rule:**

- HTTP method represents the action.
- URL represents the resource.

### 2.2 Resource Naming Rules

1. Use plural nouns.
2. Use lowercase letters.
3. Use hyphens for multiple words.
4. Use resource IDs for individual records.
5. Use nested resources for related entities.
6. Avoid action names in URLs.

Examples:

```http
/api/v1/mentors
/api/v1/mentors/10
/api/v1/mentors/10/availability
/api/v1/courses/5/assessments
```

### 2.3 API Versioning

API versioning helps maintain compatibility when APIs change.

Examples:

```http
/api/v1/mentors
/api/v2/mentors
```

Existing clients can continue using v1 while newer clients migrate to v2.

---

## 3. HTTP Methods

HTTP methods specify the operation that the client wants to perform.

| Method | Purpose | Example |
|---|---|---|
| GET | Retrieve data | GET /mentors |
| POST | Create a resource | POST /mentors |
| PUT | Replace an entire resource | PUT /mentors/10 |
| PATCH | Partially update a resource | PATCH /mentors/10 |
| DELETE | Delete a resource | DELETE /mentors/10 |

### Examples

**GET – Retrieve mentors**

```http
GET /api/v1/mentors
```

**POST – Create a mentor**

```http
POST /api/v1/mentors
```

Request:

```json
{
  "name": "Arun",
  "email": "arun@gmail.com"
}
```

**PUT – Replace mentor details**

```http
PUT /api/v1/mentors/10
```

**PATCH – Update mentor name**

```http
PATCH /api/v1/mentors/10
```

Request:

```json
{
  "name": "Arun Kumar"
}
```

**DELETE – Delete mentor**

```http
DELETE /api/v1/mentors/10
```

---

## 4. HTTP Status Codes

Status codes indicate the result of an HTTP request.

| Status Code | Meaning | Usage |
|---|---|---|
| 200 | OK | Request successful |
| 201 | Created | Resource created successfully |
| 204 | No Content | Successful operation without response body |
| 400 | Bad Request | Invalid request |
| 401 | Unauthorized | Authentication missing or invalid |
| 403 | Forbidden | User does not have permission |
| 404 | Not Found | Resource does not exist |
| 409 | Conflict | Duplicate email or conflicting operation |
| 422 | Unprocessable Content | Request contains semantically invalid data |
| 500 | Internal Server Error | Unexpected server error |

### 401 vs 403

**401 Unauthorized:**
The user has not provided valid authentication credentials.

**403 Forbidden:**
The user is authenticated but does not have permission.

Example:

A MENTEE tries to approve a MENTOR.

Response:

```http
403 Forbidden
```

---

## 5. Idempotency

Idempotency means performing the same request multiple times produces the same intended server state as performing it once.

Example:

```http
DELETE /api/v1/mentors/10
```

First request deletes the mentor.

Repeating the request does not change the final state.

| HTTP Method | Idempotent | Safe |
|---|---|---|
| GET | Yes | Yes |
| POST | Usually No | No |
| PUT | Yes | No |
| PATCH | Depends on implementation | No |
| DELETE | Yes | No |

Safe methods do not modify server state.

Idempotent methods produce the same intended result when repeated.

---

## 6. Statelessness

Statelessness means the server does not depend on remembering previous requests to process the current request.

In the JFS-57 platform, JWT authentication is used.

Example:

```http
GET /api/v1/mentees/20/sessions
Authorization: Bearer JWT_TOKEN
```

The backend validates the JWT token for the request.

Each request contains the necessary authentication information.

---

## 7. HATEOAS Awareness

HATEOAS stands for Hypermedia as the Engine of Application State.

It allows API responses to provide links to related resources and available actions.

Example:

```json
{
  "id": 10,
  "name": "Arun",
  "status": "PENDING",
  "_links": {
    "self": "/api/v1/mentors/10",
    "approve": "/api/v1/admin/mentors/10/verification"
  }
}
```

The client can discover related actions through API response links.

---

# 8. JFS-57 Mentor–Mentee Platform API Design

## 8.1 Authentication APIs

| Resource | Method | URL | Request | Response | Status |
|---|---|---|---|---|---|
| Authentication | POST | /api/v1/auth/register | Name, email, password, role | Created user | 201 |
| Authentication | POST | /api/v1/auth/login | Email, password | JWT token | 200 |
| Authentication | POST | /api/v1/auth/logout | Auth token | No content | 204 |
| Authentication | GET | /api/v1/auth/me | JWT token | Current user | 200 |

Public registration only allows MENTOR and MENTEE roles. ADMIN creation is restricted to authorized administrators.

## 8.2 User and Profile APIs

| Resource | Method | URL | Request | Response | Status |
|---|---|---|---|---|---|
| User | GET | /api/v1/users/me | JWT token | User profile | 200 |
| User | PATCH | /api/v1/users/me | Profile fields | Updated profile | 200 |
| Mentor | GET | /api/v1/mentors | Query parameters | Mentor list | 200 |
| Mentor | GET | /api/v1/mentors/{id} | Mentor ID | Mentor details | 200 |
| Mentor | PATCH | /api/v1/mentors/me | Profile fields | Updated mentor | 200 |
| Mentee | GET | /api/v1/mentees/me | JWT token | Mentee profile | 200 |
| Mentee | PATCH | /api/v1/mentees/me | Profile fields | Updated mentee | 200 |

## 8.3 Mentor Verification APIs

| Resource | Method | URL | Request | Response | Status |
|---|---|---|---|---|---|
| Pending Mentors | GET | /api/v1/admin/mentors/pending | Admin token | Pending mentor list | 200 |
| Verification | PATCH | /api/v1/admin/mentors/{id}/verification | Approval status, remarks | Updated verification | 200 |
| Mentor | GET | /api/v1/admin/mentors/{id} | Mentor ID | Mentor details | 200 |

Only ADMIN can approve or reject mentor verification.

## 8.4 Skills and Availability APIs

| Resource | Method | URL | Request | Response | Status |
|---|---|---|---|---|---|
| Skill | GET | /api/v1/skills | None | Skill list | 200 |
| Skill | POST | /api/v1/skills | Skill name | Created skill | 201 |
| Mentor Skills | GET | /api/v1/mentors/{id}/skills | Mentor ID | Skill list | 200 |
| Mentor Skills | PUT | /api/v1/mentors/me/skills | Skill IDs | Updated skills | 200 |
| Availability | GET | /api/v1/mentors/{id}/availability | Mentor ID | Availability list | 200 |
| Availability | PUT | /api/v1/mentors/me/availability | Availability details | Updated availability | 200 |

## 8.5 Session APIs

| Resource | Method | URL | Request | Response | Status |
|---|---|---|---|---|---|
| Session | POST | /api/v1/sessions | Mentor ID, date, time | Created session | 201 |
| Session | GET | /api/v1/sessions | Filters | Session list | 200 |
| Session | GET | /api/v1/sessions/{id} | Session ID | Session details | 200 |
| Session | PATCH | /api/v1/sessions/{id} | Editable fields | Updated session | 200 |
| Cancellation | PATCH | /api/v1/sessions/{id}/cancellation | Cancellation reason | Updated session | 200 |
| Completion | PATCH | /api/v1/sessions/{id}/completion | Completion details | Completed session | 200 |

## 8.6 Course and Assessment APIs

| Resource | Method | URL | Request | Response | Status |
|---|---|---|---|---|---|
| Course | POST | /api/v1/courses | Course details | Created course | 201 |
| Course | GET | /api/v1/courses | Filters | Course list | 200 |
| Course | GET | /api/v1/courses/{id} | Course ID | Course details | 200 |
| Enrollment | POST | /api/v1/courses/{id}/enrollments | Mentee details | Enrollment | 201 |
| Assessment | POST | /api/v1/courses/{id}/assessments | Assessment details | Created assessment | 201 |
| Attempt | POST | /api/v1/assessments/{id}/attempts | Answers | Assessment result | 201 |
| Certificate | GET | /api/v1/mentees/me/certificates | JWT token | Certificate list | 200 |

## 8.7 Payment APIs

| Resource | Method | URL | Request | Response | Status |
|---|---|---|---|---|---|
| Payment | POST | /api/v1/payments | Session ID, payment details | Payment created | 201 |
| Payment | GET | /api/v1/payments/{id} | Payment ID | Payment details | 200 |
| Verification | POST | /api/v1/payments/{id}/verification | Payment reference | Verification result | 200 |
| Refund | POST | /api/v1/payments/{id}/refunds | Refund reason | Refund request | 201 |

Payment verification must be performed using trusted payment-provider information, not by blindly trusting client-submitted payment status.

---

# 9. API Design Review – Correcting Bad Endpoints

| No. | Bad Endpoint | Correct REST Endpoint |
|---|---|---|
| 1 | GET /getAllMentors | GET /api/v1/mentors |
| 2 | GET /deleteBook?id=5 | DELETE /api/v1/books/5 |
| 3 | POST /createStudent | POST /api/v1/students |
| 4 | GET /getAllSessions | GET /api/v1/sessions |
| 5 | POST /updateMentor/10 | PATCH /api/v1/mentors/10 |
| 6 | GET /getStudentById/5 | GET /api/v1/students/5 |
| 7 | GET /approveMentor/10 | PATCH /api/v1/admin/mentors/10/verification |
| 8 | POST /deleteCourse/5 | DELETE /api/v1/courses/5 |
| 9 | GET /getPayments | GET /api/v1/payments |
| 10 | POST /updateStudentName/5 | PATCH /api/v1/students/5 |

---

# 10. Conclusion

In Day 27, I learned:

1. REST architectural principles.
2. HTTP methods and their purposes.
3. Resource naming conventions.
4. HTTP status codes.
5. Idempotency and safe methods.
6. Statelessness and JWT authentication.
7. HATEOAS awareness.
8. API versioning.
9. Designing REST APIs for a real-world application.

I designed REST API contracts for the JFS-57 Mentor–Mentee Learning Platform.

**Day 27 Outcome:** Designed RESTful API endpoints following standard naming conventions, HTTP methods, and appropriate status codes.

**Note:** This document describes the API design. It does not mean every listed endpoint has already been implemented in Spring Boot.
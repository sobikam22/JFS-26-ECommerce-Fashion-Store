# Token-based authentication and role-based authorization

Node.js (20.6+), Express, JWT, bcrypt.

## Run
    npm install
    cp .env.example .env    # then set JWT_SECRET
    npm start
    npm test                # does not need .env

## Test credentials (test only)
| Username | Password | Role |
|---|---|---|
| admin1 | Admin@Test123 | ADMIN |
| student1 | Student@Test123 | STUDENT |

## Endpoints
| Method and path | Access |
|---|---|
| GET /public/health | Public |
| POST /auth/login, /auth/refresh, /auth/logout | Public (credential or token in body) |
| GET /api/profile | ADMIN, STUDENT |
| GET /api/student/courses | STUDENT |
| GET /api/admin/users | ADMIN |

## Submission items
- Flow diagram: [docs/security-flow.md](docs/security-flow.md)
- Configuration: [src/config.js](src/config.js), [src/auth.js](src/auth.js), [src/app.js](src/app.js)
- Concepts: [docs/token-concepts.md](docs/token-concepts.md)
- Test evidence: [evidence/](evidence/)
- Review checklist: [docs/security-review-checklist.md](docs/security-review-checklist.md)

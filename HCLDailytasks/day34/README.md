# Day 34: AI Integration (Spring Boot)

**Topics:** generating controllers, DTOs and repositories with Copilot; reviewing AI output for REST violations and missing validations.
**Task:** generate a full CRUD module with Copilot from **one prompt**, review it against the REST + validation checklist, fix at least 5 issues.
**Project task:** generate the boilerplate of my second module with Copilot, review and fix it, and log the issues in `AI-USAGE.md`.
**Verification:** at least 5 violations found and fixed.

## What I learned
AI tools write code that **compiles and looks right** but often breaks REST rules, validation and layering. The skill is not generating
code, it is **reviewing** it. Rule: *never accept code I cannot explain line by line.*

### The seven mistakes AI makes most often in Spring Boot
| # | AI mistake | Why it is wrong | The fix |
|---|---|---|---|
| 1 | Entity used as request and response body | Exposes table structure and internal fields; lazy relations break JSON; clients can set ids | Separate request/response DTO records |
| 2 | Wrong status codes (200 for create, 200 with text for delete) | Clients rely on status codes | `201` on create, `204` on delete, `404` / `409` / `400` for errors |
| 3 | Verbs in URLs (`/createUser`, `/getAll`, `/delete/5`) | The HTTP method is the verb; URLs are nouns | `POST /api/v1/users`, `GET /api/v1/users`, `DELETE /api/v1/users/5` |
| 4 | Missing `@Valid` and constraints | Bad data reaches the database; 500 errors instead of 400 | `@Valid @RequestBody` + `@NotBlank`, `@Email`, `@Positive` on the DTO |
| 5 | Field injection (`@Autowired` on a field) | Hidden dependencies, not `final`, hard to test | Constructor injection |
| 6 | No pagination (`findAll()` returns everything) | Slow and memory-hungry as data grows | `Pageable`, default 20, max 100 |
| 7 | Missing `@Transactional` on multi-step writes | A failure halfway leaves half-saved data | `@Transactional` on the service method |

More to watch: `Optional.get()` (a 500 instead of a 404), business logic inside the controller, catching `Exception` and hiding it,
`/api` without a version, passwords or tokens in logs, SQL built by string concatenation, no `equals`/`hashCode` on entities,
hard-coded secrets, and tests that only check the happy path.

### Writing a good prompt
A vague prompt gives vague code. A good prompt states the **stack, the layers, the rules and the output format**.

| Vague | Specific |
|---|---|
| "Make a CRUD for publishers" | See `prompt-for-copilot.md` (Spring Boot 4, layers, DTO records, `@Valid`, status codes, pagination, `@Transactional`, ProblemDetail) |

### My review process
1. **Generate** with one prompt (`prompt-for-copilot.md`), save the raw output unchanged.
2. **Read** every file against `review-checklist.md`.
3. **Log** each violation in `AI-USAGE.md` (what it generated, the rule, the fix).
4. **Fix** it, run the app and the tests, and check the endpoint with Postman or Swagger.
5. **Improve the prompt** so the next generation avoids the mistake.

## Files in this folder
| File | Purpose |
|---|---|
| `prompt-for-copilot.md` | The one prompt to paste into Copilot Chat (and a project version) |
| `review-checklist.md` | The REST + validation + layering checklist to review against |
| `AI-USAGE.md` | **The deliverable:** the review log. Fill it with the issues from the real Copilot output |
| `examples/` | Study material: a typical flawed AI draft next to the corrected version (`.txt` so they are not compiled) |

## How to do the task (about 45 minutes)
1. Open the Books API (Day 32 or 33) in IntelliJ with Copilot enabled.
2. Paste the prompt from `prompt-for-copilot.md` into **Copilot Chat** and generate the `Publisher` module into a **new branch**
   (`git checkout -b day34-ai-publisher`). Commit the raw output first with the message `chore: raw Copilot output (unreviewed)`.
3. Go through `review-checklist.md`. Every time something fails, add a row to the table in `AI-USAGE.md`.
4. Fix at least 5 issues (one commit per fix: `fix: use constructor injection in PublisherController`).
5. Run the app and test every endpoint, including a bad request and a missing id.
6. Do the same for the **second module of the project**, then commit `AI-USAGE.md`.

## Key points to remember
- AI is a fast first draft, **not** a reviewer. I stay responsible for the code.
- The checklist is the same one a human reviewer uses (Day 35).
- Documenting the mistake and the fix is what shows understanding.

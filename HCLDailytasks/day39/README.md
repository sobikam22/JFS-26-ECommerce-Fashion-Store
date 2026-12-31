# Day 39: AI Integration (Security)

**Topics:** reviewing Copilot-generated security configurations; identifying flaws in AI-written authentication code.
**Task (Flaw Hunt):** review 3 AI-generated security configurations provided by the trainer, find **all** the flaws and fix them.
**Project task:** ask Copilot to review my `SecurityFilterChain`, verify every suggestion, and log the results in `AI-USAGE.md`.
**Verification:** all planted flaws found.

## What I learned
AI tools produce security code that compiles, starts and "works", but is often **unsafe by default**: it opens too much, trusts the client,
hard-codes secrets and logs sensitive data. A working login proves nothing about security. Review with a checklist, never by feel.

### The typical flaws in AI-generated security code
| Flaw | Why it is dangerous | Safe version |
|---|---|---|
| `permitAll()` too broad (`/api/**`, `/auth/**`, `anyRequest().permitAll()`) | Default allow: new endpoints are public by accident | List the exact public URLs, end with `anyRequest().authenticated()` |
| Matcher without `/**` (`"/admin"`) | Protects only that one path, not `/admin/users` | `"/admin/**"` |
| `hasAuthority("ADMIN")` vs `hasRole("ADMIN")` | `roles("ADMIN")` creates `ROLE_ADMIN`; a mismatch locks admins out or leads to "just open it" | Use `hasRole` consistently |
| CSRF disabled "to make Postman work" | Safe only for a stateless API with header tokens; unsafe for cookie sessions | Disable only with a stated reason |
| Sessions not stateless in a JWT API | A session cookie is created and CSRF matters again | `SessionCreationPolicy.STATELESS` |
| Hard-coded or weak secrets (`"secret"`) | Anyone who reads the code or guesses the key forges admin tokens | 32+ random bytes from an environment variable or vault |
| No token expiry | A stolen token works forever | 5 to 15 minute access token plus a refresh token |
| Role taken from a request header or body | The client chooses its own privileges | Role only from the verified token or the database |
| CORS `*` with credentials | Any website can act as the user | Explicit origin list |
| Tokens, passwords or headers in logs | Logs are widely readable and kept for months | Log events, never secrets |
| Missing ownership check (IDOR / BOLA) | User A reads user B's data by changing an id | Query by id **and** owner; 404 otherwise |
| User id from a request parameter | The client decides whose data it sees | Take it from `Authentication` |
| Entity returned as response | Password hash and internal fields leak | DTOs |
| Weak or plain password storage (`{noop}`, MD5) | Database leak means every password is known | BCrypt (or Argon2) |
| Actuator, H2 console or stack traces exposed | Free reconnaissance and secrets | Expose only `health`; disable consoles; `include-stacktrace=never` |
| Deprecated or removed APIs (`WebSecurityConfigurerAdapter`, `antMatchers`, `authorizeRequests`, `.and()`) | Will not compile on Spring Security 6/7 (Spring Boot 4); shows the AI is out of date | Lambda DSL with `SecurityFilterChain` and `requestMatchers` |

### How to hunt flaws in a configuration (systematic, about 10 minutes per file)
Read in this order and write down every finding with its line:
1. **URL rules, top to bottom**: is each `permitAll` really public? Are paths complete (`/**`)? What does the **last** rule do (default allow or deny)?
2. **Authentication**: how are users stored, how are passwords hashed, are there default credentials?
3. **Session, CSRF, CORS, headers**: do these match the kind of client (browser with cookies versus API with tokens)?
4. **Tokens (if JWT)**: secret source and length, algorithm, expiry, claims validated, revocation, where the role comes from.
5. **Authorization inside the code**: ownership checks, ids taken from the client, `Optional.get()`.
6. **Data in responses**: entities, error messages that reveal too much.
7. **Logging and configuration**: tokens in logs, actuator, stack traces, secrets in properties.
Then classify each finding with OWASP (A01, A02, A05, A07, A09) and a severity.

## Files in this folder
| File | Purpose |
|---|---|
| `security-review-checklist.md` | The full checklist used for the hunt and for the project review |
| `flaw-hunt-report-template.md` | **The deliverable:** one table of findings per configuration. Fill it from the trainer's three configurations |
| `practice/` | Three configurations with planted flaws (written by me for training, as the trainer's files were not available when this was prepared), and `answer-key.md` to check my work afterwards |
| `copilot-security-review-prompt.md` | Prompts for asking Copilot to review my `SecurityFilterChain`, and for questioning its answer |
| `AI-USAGE-security.md` | The log of Copilot's suggestions and how I verified each one (add it to the project's `AI-USAGE.md`) |

## Steps
1. **Practice first (30 minutes):** hunt through the three files in `practice/` using the order above, write findings in a copy of the template, then compare with `answer-key.md`. Note what I missed and why.
2. **Do the real hunt:** open the trainer's three configurations, review each one with `security-review-checklist.md`, and complete `flaw-hunt-report-template.md` (rename it `flaw-hunt-report.md`). For every flaw write the corrected code.
3. **Project task:** open my `SecurityFilterChain` (the JWT configuration from the previous module). Paste it into Copilot Chat with the first prompt in `copilot-security-review-prompt.md`.
4. **Verify every suggestion** (never apply blindly): is it correct for **Spring Security 7 / Spring Boot 4**? Does it break an existing test? Prove it with a test or a request, then fill `AI-USAGE-security.md`.
5. Ask Copilot the second prompt ("which of your suggestions could be wrong?") and record what it admits.
6. Compare: which flaws did **I** find that Copilot missed, and the reverse? Write one lesson.
7. Commit: `docs: add day 39 flaw hunt report and AI security review log`.

## Key points to remember
- Security review is mostly asking **"who can call this, and as whom?"** for every URL.
- Default **deny**; open things deliberately and narrowly.
- Never trust anything that comes from the client: ids, roles, headers, parameters.
- Secrets never live in code, logs or Git.
- AI is a good second pair of eyes and a poor only pair of eyes: it missed things in my review, and I caught things it got wrong.

## Interview questions
- *What is IDOR / BOLA and how do you prevent it?* "Changing an id to read someone else's data. Every query that returns user data filters by the authenticated user, and a foreign id returns 404."
- *When can you disable CSRF?* "For a stateless API that authenticates with an `Authorization` header and uses no cookies. Not for session-cookie apps."
- *Why is `anyRequest().permitAll()` dangerous?* "It is default allow: any endpoint I forget to list is public."
- *What makes a JWT secure?* "A long random secret from the environment, a pinned algorithm, a short expiry, validated issuer and expiry, a refresh token with rotation, and a revocation list for logout."
- *Would you trust AI-written security code?* "As a draft only. I review it with a checklist, test every rule, and I know the current Spring Security APIs."

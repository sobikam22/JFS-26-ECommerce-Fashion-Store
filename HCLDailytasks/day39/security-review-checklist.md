# Spring Security review checklist

Mark **Pass / Fail / N.A.** and write the file and line for every Fail.

## 1. URL authorization
- [ ] The last rule is `anyRequest().authenticated()` (or `denyAll()`): **default deny**
- [ ] Every `permitAll` is intentionally public, and as narrow as possible (`/auth/login`, not `/auth/**`)
- [ ] Patterns cover sub-paths (`/admin/**`, not `/admin`)
- [ ] Rules are ordered from specific to general
- [ ] `hasRole("X")` is used for `ROLE_X` (no `hasAuthority("X")` mix-ups)
- [ ] Sensitive areas (`/admin/**`, actuator, consoles) are restricted or not exposed at all

## 2. Authentication and passwords
- [ ] Passwords are hashed with BCrypt or Argon2 (never `{noop}`, MD5, SHA-1, or plain text)
- [ ] No default or hard-coded credentials in the code or properties
- [ ] Login errors are generic ("Invalid username or password") and do not reveal which part was wrong
- [ ] Password reset and registration do not reveal which accounts exist
- [ ] Rate limiting or lockout exists for login (or is on the to-do list)

## 3. Sessions, CSRF, CORS, headers
- [ ] Cookie-session app: CSRF is **on**; session fixation protection is on
- [ ] Token API: sessions are `STATELESS`, and CSRF is disabled with a written reason
- [ ] CORS lists explicit origins, methods and headers (no `*` together with credentials)
- [ ] Default security headers are kept (frame options, content-type options, HSTS over HTTPS)
- [ ] HTTPS is enforced in production

## 4. JWT specifics
- [ ] Secret is at least 32 random bytes, comes from the environment or a vault, and is checked at startup
- [ ] Algorithm is pinned (no `none`, no algorithm confusion)
- [ ] Token has `exp` (access token 5 to 15 minutes), `iss`, `sub`, `jti`
- [ ] Signature, expiry and issuer are validated on every request
- [ ] Role and identity come **only** from the verified token or the database, never from a header or body
- [ ] Refresh tokens are random, stored hashed, rotated on use, and reuse is detected
- [ ] Logout revokes the refresh token and the access token's `jti`
- [ ] Tampered, expired and wrong-key tokens return 401 (tested)

## 5. Authorization inside the application (BOLA / IDOR)
- [ ] Every read, update and delete of user data is filtered by the authenticated user (query by id **and** owner)
- [ ] A foreign id returns 404 (or 403), never the data
- [ ] The user id is taken from `Authentication`, never from a parameter or body
- [ ] Admin-only operations are protected on the server, not just hidden in the UI
- [ ] Tests exist for "user A cannot access user B's resource"

## 6. Data exposure
- [ ] Responses are DTOs; no password hash, token, or internal field leaks
- [ ] Error responses are generic: no stack traces, SQL, or class names
- [ ] `Optional.get()` is not used (a missing record is a 404, not a 500)

## 7. Logging and configuration
- [ ] No tokens, passwords, `Authorization` headers, card or personal data in logs
- [ ] Secrets (database, JWT, API keys) come from environment variables
- [ ] Database user has least privilege (not `root`)
- [ ] Actuator exposes only `health` (and what monitoring needs), details only when authorized
- [ ] H2 console and other dev tools are off outside development
- [ ] `server.error.include-stacktrace=never`

## 8. Code and dependencies
- [ ] Uses the Spring Security 6/7 style: `SecurityFilterChain` bean, lambda DSL, `requestMatchers` (no `WebSecurityConfigurerAdapter`, `antMatchers`, `authorizeRequests`)
- [ ] Dependencies are current and have no known critical vulnerabilities
- [ ] Security rules have tests

## Severity guide
**Critical:** account takeover, admin access, data breach. **High:** serious but needs a condition. **Medium:** weakens other controls. **Low:** hardening.

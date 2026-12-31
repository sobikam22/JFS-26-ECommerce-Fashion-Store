# Prompts for the Copilot security review

## 1. Review my SecurityFilterChain (paste my real configuration after the prompt)
```
You are a Spring Security reviewer. The project uses Spring Boot 4 and Spring Security 7, Java 21, JWT bearer authentication
(stateless REST API, no cookies).

Review the following configuration. Report EVERY security flaw you find. For each one give:
1. the exact line or rule,
2. what is wrong and how it could be exploited,
3. the OWASP Top 10 category and a severity (Critical / High / Medium / Low),
4. the corrected code, using only APIs that exist in Spring Security 7 (lambda DSL, SecurityFilterChain, requestMatchers).

Check at least: default allow or deny, permitAll breadth, matcher patterns, role vs authority naming, CSRF reasoning, session policy,
CORS, security headers, password encoding, JWT secret source and length, expiry, algorithm pinning, claim validation, where the role
comes from, ownership checks, token or secret logging, error messages, actuator and console exposure.

CONFIGURATION:
[paste SecurityConfig and the JWT filter here]
```

## 2. Challenge the answer (always send this second)
```
Now review YOUR OWN answer:
- Which of your suggestions could be wrong, outdated for Spring Security 7, or could break existing behaviour?
- Which suggestion would you NOT apply without a test, and why?
- What did you not check? Which security problems cannot be seen from this configuration alone?
```

## 3. Ownership check review (project services)
```
Here is my OrderService and OrderController. List every place where one authenticated user could read, change or delete
another user's data (IDOR / BOLA). Show the corrected query or method for each.
[paste code]
```

## 4. Generate security tests
```
Write MockMvc tests for this security configuration: no token (401), tampered token (401), expired token (401), wrong role (403),
user B requesting user A's order (404), and a valid request (200). Use Spring Boot 4 test annotations.
```

# How to verify each Copilot suggestion (before applying it)
| Question | How to check |
|---|---|
| Does the API exist in my version? | The code compiles on Spring Boot 4 (Security 7). Suggestions using `antMatchers`, `authorizeRequests`, `WebSecurityConfigurerAdapter` or `.and()` are outdated |
| Is the advice correct for my kind of app? | "Enable CSRF" is right for cookie sessions and unnecessary for a stateless bearer API |
| Does it fix the real problem? | Reproduce the flaw first (a request that should fail), apply the change, repeat the request |
| Does it break something? | Run the full test suite |
| Is it complete? | Compare with `security-review-checklist.md` for what it did not mention |

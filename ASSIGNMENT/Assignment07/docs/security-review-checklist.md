# Security review checklist

## Part A: review of `sample-insecure-config.js`
| # | Weakness | Severity | Fix |
|---|---|---|---|
| 1 | Weak secret hard-coded in source | Critical | Long random secret from environment or secret manager |
| 2 | `jwt.decode` does not verify the signature | Critical | `jwt.verify` with a fixed algorithm list |
| 3 | Role taken from the request body | Critical | Read the role from the server's user record |
| 4 | Admin route has no authentication or role check | Critical | Add authenticate and authorize middleware |
| 5 | Password placed in the token payload | Critical | Put only ID and role in the token |
| 6 | Returns whole user records | High | Return only the needed fields |
| 7 | No token expiry | High | Short `exp` |
| 8 | No rate limit on login | High | Rate limit and monitor failures |
| 9 | Plain HTTP | High | HTTPS with HSTS |
| 10 | Any origin and header allowed by CORS | Medium | Allow-list trusted origins |
| 11 | Stack traces sent to clients | Medium | Generic error message, log details server-side |
| 12 | No issuer or audience check | Medium | Set and verify both |

## Part B: this project
- [x] Secret read from environment, minimum length enforced
- [x] Passwords hashed with bcrypt
- [x] Signature, algorithm, expiry, issuer and audience verified
- [x] Role-based access control on protected routes
- [x] Login rate limit for failed attempts
- [x] Refresh rotation, reuse detection, logout
- [ ] HTTPS and HSTS (needs deployment setup)
- [ ] Persistent user and token store
- [ ] Immediate access-token revocation
- [ ] HttpOnly cookie for refresh token
- [ ] Audit logging of security events
- [ ] Multi-factor authentication for ADMIN

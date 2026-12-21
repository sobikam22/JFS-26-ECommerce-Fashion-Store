# Token expiry, signature validation and refresh-token risks

## Expiry
The `exp` claim sets when a token stops being accepted. A short life (15 minutes here) limits how long a stolen access token is useful. A JWT cannot easily be revoked before it expires, so logout here does not cancel an access token already issued.

## Signature validation
A JWT is `header.payload.signature`. The payload is only encoded, not encrypted, so anyone can read it: never put secrets in it. The server recomputes the HMAC-SHA256 signature with its secret. Changing any claim (for example STUDENT to ADMIN) breaks the match. The server must also fix the allowed algorithm (rejecting `alg: none`) and check `iss`, `aud` and `exp`.

## Refresh-token risks
| Risk | Mitigation | In this project |
|---|---|---|
| Theft gives long-term access | Rotate on every use | Yes |
| Stolen token replayed | Detect reuse, revoke the session | Yes |
| Database leak exposes tokens | Store only hashes | Yes (in memory) |
| Session lives forever | Absolute expiry | Yes, 7 days |
| XSS reads browser storage | HttpOnly, Secure, SameSite cookie, plus CSRF protection | No, returned in JSON |
| Tokens lost on restart / multiple servers | Shared persistent store | No |
| Stolen token used before the real user | Device binding, monitoring, password-change revocation | No |

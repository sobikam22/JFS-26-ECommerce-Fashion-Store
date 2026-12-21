# Login to protected request flow

```mermaid
sequenceDiagram
    participant C as Client
    participant A as Auth endpoints
    participant F as Auth filter
    participant R as Protected resource
    C->>A: POST /auth/login (username, password)
    A->>A: Verify bcrypt hash
    alt Wrong credentials
        A-->>C: 401
    else Correct
        A-->>C: Access token (15 min) + refresh token (7 days)
    end
    C->>F: GET /api/... with Authorization: Bearer token
    F->>F: Check signature, algorithm, expiry, issuer, audience
    alt Invalid or expired
        F-->>C: 401
    else Valid, wrong role
        F-->>C: 403
    else Valid, allowed role
        F->>R: Forward request
        R-->>C: 200 + data
    end
    C->>A: POST /auth/refresh (refresh token)
    A-->>C: New token pair (old refresh token can no longer be used)
```

## Explanation
1. The user logs in once with a password.
2. The server checks it and issues a short-lived signed access token and a refresh token.
3. The client sends the access token with each protected request.
4. The server authenticates the token (401 on failure), then checks the role (403 on failure).
5. When the access token expires, the client uses the refresh token to get a new pair.

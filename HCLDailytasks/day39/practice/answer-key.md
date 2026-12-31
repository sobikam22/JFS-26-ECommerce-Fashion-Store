# Answer key for the three practice configurations

Do the hunt first (see `README.md`), then compare. **Severity** is a guide: Critical = takeover or data breach, High = serious, Medium = needs another weakness, Low = hardening.
OWASP categories are from the OWASP Top 10 (2021): A01 Broken Access Control, A02 Cryptographic Failures, A05 Security Misconfiguration, A07 Identification and Authentication Failures, A09 Security Logging and Monitoring Failures.

---
## Config 1: `Config1_QuickStartSecurity` (9 flaws)
| # | Where | Flaw | OWASP | Severity | Fix |
|---|---|---|---|---|---|
| 1 | `.requestMatchers("/api/**").permitAll()` | The whole API is public | A01 | Critical | Open only the endpoints that must be public (for example `GET /api/products/**`) |
| 2 | `.anyRequest().permitAll()` | **Default allow**: every new endpoint is public until someone remembers to protect it | A01 | High | `anyRequest().authenticated()` (default deny) |
| 3 | `.requestMatchers("/admin")` | Matches only the exact path `/admin`, **not** `/admin/users` or `/admin/reset` | A01 | High | `"/admin/**"` |
| 4 | `.requestMatchers("/h2-console/**").permitAll()` | Database admin console open to everyone | A05 | Critical | Remove; if needed in development only, enable it in the `dev` profile and protect it |
| 5 | `frameOptions(frame -> frame.disable())` | Disables clickjacking protection for the whole app (done to make the H2 console work) | A05 | Medium | Remove, or `sameOrigin()` in dev only |
| 6 | `csrf.disable()` with HTTP Basic and sessions | Browsers cache Basic credentials and send them automatically: CSRF is possible. No stateless policy either | A01 / A05 | High | Keep CSRF on for browser clients; disable it only for a stateless token API, and say why in a comment |
| 7 | `User.withUsername("admin")...password("admin123")` | Hard-coded default credentials in source code (and in Git) | A07 / A02 | Critical | Users in the database; initial admin password from an environment variable, changed at first login |
| 8 | `"{noop}admin123"` | Password stored in plain text | A02 | Critical | `BCryptPasswordEncoder` and store only hashes |
| 9 | `httpBasic` with no HTTPS requirement | Credentials travel with every request; without TLS they are readable | A02 | Medium | Enforce HTTPS (TLS at the server or proxy, redirect HTTP, HSTS) |

**Fixed version**
```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()     // only what must be public
            .requestMatchers("/admin/**").hasRole("ADMIN")                       // /** covers sub-paths
            .anyRequest().authenticated())                                       // default deny
        .httpBasic(Customizer.withDefaults());                                   // CSRF stays ON (default); serve over HTTPS only
    return http.build();
}

@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
// users are loaded from the database by a UserDetailsService; no credentials in the code,
// no H2 console, default frame options kept.
```

---
## Config 2: `Config2_JwtSecurity` (13 flaws)
| # | Where | Flaw | OWASP | Severity | Fix |
|---|---|---|---|---|---|
| 1 | `SECRET = "secret"` | Signing secret hard-coded in source | A02 | Critical | Read from an environment variable or secret manager |
| 2 | `"secret".getBytes()` | Key is 6 bytes (48 bits). HS256 needs at least 256 bits, and a guessable word can be brute-forced; anyone who finds it can forge admin tokens | A02 | Critical | At least 32 random bytes, checked at startup |
| 3 | `generateToken` | No `exp` claim: a stolen token works **forever** | A07 | High | Short-lived access token (5 to 15 minutes) plus a refresh token |
| 4 | `.requestMatchers("/auth/**").permitAll()` | Too broad: also opens logout, register-admin, reset or any future `/auth/...` endpoint | A01 | Medium | List exactly `/auth/login` and `/auth/refresh` |
| 5 | `.anyRequest().permitAll()` | Default allow: a request with an **invalid** token still reaches every unlisted endpoint | A01 | High | `anyRequest().authenticated()` |
| 6 | No `sessionManagement` | Session cookie is still created; CSRF is disabled with no stated reason | A05 | Medium | `SessionCreationPolicy.STATELESS`, and comment why CSRF is off (no cookies are used for auth) |
| 7 | CORS: `*` origins + `allowCredentials(true)` + all methods and headers | Any website can call the API with the user's credentials | A05 | High | Explicit list of allowed origins, methods and headers |
| 8 | `request.getHeader("X-Role")` | The **client chooses its own role**: privilege escalation to admin with one header | A01 | Critical | Take the role only from the verified token claim |
| 9 | `new SimpleGrantedAuthority(role)` | Any claim string becomes an authority, without the `ROLE_` convention or an allow-list, so `hasRole` rules misbehave | A01 | Medium | Map to a known enum and prefix `ROLE_` |
| 10 | `log.info("Authorization header: {}", header)` | Bearer token written to the logs | A09 | High | Never log tokens or headers |
| 11 | `log.error("Invalid token: " + token, e)` | Token logged again (and string-concatenated) | A09 | High | Log a generic message and the correlation id only |
| 12 | `header.replace("Bearer ", "")` | Accepts a header without the prefix and removes the text anywhere in the value | A07 | Low | `startsWith("Bearer ")` then `substring(7)` |
| 13 | `Jwts.parser().setSigningKey(...)` | No pinned algorithm, issuer or audience check, no `jti` for revocation or logout | A07 | Medium | Pin HS256, validate `iss` and `exp`, add `jti` and a revocation list |

**Fixed version (the important parts)**
```java
http
    .cors(cors -> cors.configurationSource(corsConfigurationSource()))
    .csrf(csrf -> csrf.disable())      // OK here ONLY because auth uses a bearer header, never cookies
    .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    .authorizeHttpRequests(auth -> auth
        .requestMatchers("/auth/login", "/auth/refresh").permitAll()
        .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
        .anyRequest().authenticated())
    .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

config.setAllowedOrigins(List.of("https://shop.example.com"));
config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

// token creation
byte[] key = secretFromEnvironment();                        // at least 32 bytes, never in the code
.setExpiration(Date.from(Instant.now().plus(5, ChronoUnit.MINUTES)))
.setId(UUID.randomUUID().toString())                         // jti: lets logout revoke it

// filter
String header = request.getHeader("Authorization");
if (header != null && header.startsWith("Bearer ")) {
    String token = header.substring(7);
    try {
        Claims claims = parser.parseClaimsJws(token).getBody();           // checks signature and expiry
        Role role = Role.valueOf(claims.get("role", String.class));       // role comes ONLY from the signed token
        // ... set authentication with "ROLE_" + role
    } catch (JwtException | IllegalArgumentException e) {
        log.warn("Rejected an invalid or expired token");                 // no token in the log
    }
}
chain.doFilter(request, response);
```

---
## Config 3: `Config3_FormLoginAndOrders` (14 flaws)
| # | Where | Flaw | OWASP | Severity | Fix |
|---|---|---|---|---|---|
| 1 | `csrf.disable()` with `formLogin` | Session-cookie app with CSRF protection removed: another site can make the browser submit actions | A01 / A05 | High | Keep CSRF enabled (default) |
| 2 | `.requestMatchers("/actuator/**").permitAll()` | Operational endpoints open to the world | A05 | High | Permit only `/actuator/health` (or secure the rest with ADMIN) |
| 3 | `management.endpoints.web.exposure.include=*` | Exposes `env`, `beans`, `heapdump`, `loggers`... (secrets and memory dumps) | A05 | Critical | `include=health,info,metrics` only |
| 4 | `management.endpoint.health.show-details=always` | Internal details (database, disk) visible to anonymous users | A05 | Low | `when-authorized` |
| 5 | `hasAuthority("ADMIN")` | Users created with `roles("ADMIN")` have the authority `ROLE_ADMIN`, so the rule never matches: admins are locked out (and developers "fix" it by opening the path) | A01 | Medium | `hasRole("ADMIN")` |
| 6 | `sessionFixation(fix -> fix.none())` | An attacker can plant a session id before login and reuse it afterwards | A07 | High | Remove (the default `changeSessionId` is secure) |
| 7 | `DigestUtils.md5DigestAsHex` | MD5: fast, unsalted, broken for passwords | A02 | Critical | `BCryptPasswordEncoder` |
| 8 | `encode(raw).equals(encoded)` | Not a constant-time comparison (timing leak) | A02 | Low | Use the library encoder's `matches` |
| 9 | `getOrder(@PathVariable Long id)` | **IDOR / BOLA**: any logged-in user can read any order by changing the id | A01 | Critical | Look up by id **and** owner; return 404 if it is not theirs |
| 10 | `findById(id).get()` | A missing id throws and returns a 500 (and leaks behaviour) | A05 | Medium | `orElseThrow(NotFoundException)` mapped to 404 |
| 11 | `myOrders(@RequestParam Long userId)` | The client decides whose orders to list: change `userId` to see someone else's | A01 | Critical | Take the user from `Authentication`/`Principal`, never from a parameter |
| 12 | `me()` returns the `User` entity | The password hash and internal fields are sent to the client | A02 | High | Return a DTO (`username`, `email`) |
| 13 | `resetPassword` messages | Different answers reveal which e-mail addresses have accounts (user enumeration) | A07 | Medium | Always answer: "If the account exists, a link has been sent" |
| 14 | `spring.datasource.password=root123`, user `root`, and `server.error.include-stacktrace=always` | Hard-coded DB credentials with a super-user account; stack traces shown to users | A02 / A05 | High | Environment variables, a least-privilege DB user, `include-stacktrace=never` |

Missing controls worth mentioning: login rate limiting or lockout, security headers review (HSTS, CSP), audit logging of failed logins.

**Fixed version (the important parts)**
```java
http
    .authorizeHttpRequests(auth -> auth
        .requestMatchers("/actuator/health").permitAll()
        .requestMatchers("/admin/**").hasRole("ADMIN")
        .anyRequest().authenticated())
    .formLogin(form -> form.defaultSuccessUrl("/home", true))
    .logout(logout -> logout.logoutSuccessUrl("/login?logout"));      // CSRF and session fixation protection stay at their secure defaults

@Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

@GetMapping("/orders/{id}")
public OrderResponse getOrder(@PathVariable Long id, Authentication authentication) {
    return orderService.getOwnOrder(id, authentication.getName());     // findByIdAndOwnerUsername(...).orElseThrow(404)
}

@GetMapping("/orders")
public List<OrderResponse> myOrders(Authentication authentication) {
    return orderService.listOwnOrders(authentication.getName());
}

@GetMapping("/me")
public UserResponse me(Authentication authentication) { ... }          // DTO without the password hash

@PostMapping("/reset-password")
public String resetPassword(@RequestParam String email) {
    // send the e-mail only if the account exists, but ALWAYS return the same text
    return "If an account exists for that address, a reset link has been sent";
}
```

# Defect and Quality Summary

## Results
- Tests: 38 run, 38 passed, 0 failed, 0 skipped.
- Coverage: lines 95.5% (105/110), branches 100% (44/44), methods 96.3% (26/27).
- The only uncovered class is `App`, the `main` method that starts the server.

## What coverage proves
The covered lines and branches were executed at least once while the tests ran.
It also shows what was never executed (here, `App`).

## What coverage does not prove
- That assertions are strong enough to catch a wrong result.
- That requirements are correct or complete. A missing feature has no lines to cover.
- That the code is safe under concurrency or load, or that it is secure.
- That the application starts (`main` was not tested).

### Evidence from this project
Code was deliberately broken in a temporary copy and the tests rerun, before the last two tests were strengthened:

| Change | Result |
|---|---|
| `mark >= PASS_MARK` to `mark > PASS_MARK` | 2 tests failed (caught) |
| Stop escaping control characters 11-31 in JSON | all 36 passed (missed) |
| Raise the body limit from 4096 to 5000 bytes | all 36 passed (missed) |

Both gaps existed although those lines were covered. `highestControlCharacterIsEscaped` and
`bodySizeLimitBoundary` were added to close them. These were three manual probes, not full mutation testing.

## Scan findings
| Tool | Findings |
|---|---|
| SpotBugs, first run | 1 (`CT_CONSTRUCTOR_THROW` in `StudentApi`) |
| SpotBugs, after fix | 0 |
| PMD (quickstart rules) | 0 |
| Checkstyle (strict Sun rules) | 94 |

Severity below is my own classification by impact, not the tools' labels.

| Severity | Finding | Status |
|---|---|---|
| Low | SpotBugs: constructor could throw on a non-final class (finalizer attack risk) | Fixed: class made `final` |
| Low | Test gap: JSON control character escaping | Fixed |
| Low | Test gap: request size boundary | Fixed |
| Info | Checkstyle: FinalParameters (28), LineLength over 80 (16), JavadocVariable (15), MagicNumber (11), MissingJavadocMethod (10), DesignForExtension (6), JavadocMethod (4), HiddenField (3), JavadocPackage (1) | Accepted: style conventions |

## Known limitations (manual review)
| Severity | Limitation | Suggested action |
|---|---|---|
| High if deployed, acceptable for local coursework | No authentication or HTTPS. The server listens on loopback only. | Add both before any network exposure |
| Medium | Data is in memory and lost on restart | Use a database-backed `StudentRepository` |
| Medium | Requests are handled one at a time and no read timeout is configured, so a slow client can block others | Add an executor and timeouts |
| Low | No handler for unexpected runtime errors, so there is no consistent 500 response | Add a catch-all with logging |
| Low | Malformed URL encoding returns the Java decoder's message to the client | Return a fixed message |
| Low | `Content-Type` of POST requests is not checked | Return 415 for other types |

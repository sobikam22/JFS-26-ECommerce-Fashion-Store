# AI-USAGE.md: security review section (add to the project's AI-USAGE.md)

## 1. What I asked
| Item | Value |
|---|---|
| Tool | GitHub Copilot Chat |
| Code reviewed | `SecurityConfig` (SecurityFilterChain) and the JWT filter of my project |
| Prompt | Prompt 1 from `copilot-security-review-prompt.md`, then prompt 2 |
| Date | |

## 2. Copilot's suggestions and how I verified each one
| # | Copilot's suggestion | Correct? (Yes / No / Partly) | How I verified it (test or request) | What I did | Notes |
|---|---|---|---|---|---|
| 1 | | | | | |
| 2 | | | | | |
| 3 | | | | | |
| 4 | | | | | |
| 5 | | | | | |
| 6 | | | | | |

## 3. Suggestions that were wrong, outdated or risky
| Suggestion | Why it was wrong | Evidence |
|---|---|---|
| (for example: used `antMatchers`, or told me to disable CSRF without checking the client type) | | |

## 4. Flaws Copilot missed (found by my own review)
| Flaw | Where | Checklist item that caught it |
|---|---|---|
| | | |

## 5. Flaws I had missed that Copilot found
| Flaw | Fix |
|---|---|
| | |

## 6. Result
| Measure | Before | After |
|---|---|---|
| Open `permitAll` rules | | |
| Security tests (401/403/404 cases) | | |
| Flaws fixed | | |

## 7. Lessons
- 
- 

## 8. Checklist before I accept any AI security code
- [ ] I can explain every line
- [ ] It compiles on Spring Security 7 and uses no removed APIs
- [ ] I reproduced the problem and proved the fix with a test or request
- [ ] The full test suite is green
- [ ] No secret, token or password appears in the code, logs or Git history

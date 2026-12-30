# AI-USAGE.md

How I used AI tools (GitHub Copilot) in this project, what went wrong, and how I fixed it.
**Rule I follow: I never accept code I cannot explain.**

## 1. Tools used
| Tool | Used for | Where |
|---|---|---|
| GitHub Copilot Chat | Generating the `Publisher` CRUD module (Day 34) | Books API |
| GitHub Copilot Chat | Boilerplate for the project's second module: ________ | Fashion Store |

## 2. The prompt I used
(Paste the exact prompt. See `prompt-for-copilot.md`.)

```
...
```

## 3. Issue log: mistakes found in the AI output and how I fixed them
Fill one row for every violation you find in the **real** Copilot output (minimum 5). The "Examples to look for" below show the kind of finding that belongs here.

| # | File | What Copilot generated | Rule it breaks | Why it matters | My fix | Commit |
|---|---|---|---|---|---|---|
| 1 | | | | | | |
| 2 | | | | | | |
| 3 | | | | | | |
| 4 | | | | | | |
| 5 | | | | | | |
| 6 | | | | | | |

### Examples to look for (study notes: replace with your own findings)
| Typical AI output | Rule | Fix |
|---|---|---|
| `@Autowired private PublisherRepository repo;` in the controller | Constructor injection | Final field + constructor |
| `public Publisher create(@RequestBody Publisher p)` | DTOs, `@Valid`, status 201 | `PublisherRequest` record, `@Valid`, `@ResponseStatus(CREATED)` |
| `@GetMapping("/getAll")` returning `List<Publisher>` | No verbs in URLs, pagination | `GET /publishers` returning a page |
| `repo.findById(id).get()` | 404 instead of 500 | `orElseThrow(() -> new ResourceNotFoundException(...))` |
| `@DeleteMapping("/delete/{id}")` returning `"deleted"` | Verb in URL, status 204 | `DELETE /publishers/{id}` returning 204 |
| Service method saving two entities without `@Transactional` | Atomic multi-step writes | `@Transactional` |
| Field `website` without a URL check | Validation | `@Pattern` or `@URL` on the DTO |

## 4. What worked well in my prompts
| Prompt style | Result |
|---|---|
| Vague ("make a CRUD for publishers") | |
| Specific (stack, layers, status codes, validation, pagination) | |
| Follow-up ("rewrite the controller to use DTO records") | |

## 5. Prompt improvements I made after the review
1. 
2. 

## 6. Lessons
- 
- 

## 7. Verification
- [ ] I can explain every line of the final code
- [ ] The app runs and every endpoint was tested (success, 400, 404, 409)
- [ ] Tests pass: `.\mvnw.cmd clean test`

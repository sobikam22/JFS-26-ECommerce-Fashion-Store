# Day 35: Project Build Day, Service 1

**Topic:** consolidation of Module 6 (Spring Boot, REST, validation, JPA, Swagger, transactions). Code review guidelines for Spring Boot layers.
**Task:** pair code review: swap repositories with a partner and review each other's service against the Concept Mandate rows 5 to 6.
**Project task:** finish the first domain service: all endpoints, validation, JPA, Swagger, `@Transactional` flow.
**Deliverable:** a pull request with the review comments resolved.
**Done when:** Service 1 meets the Concept Mandate rows 5 to 6.

## Which rows are "rows 5 to 6"?
The training sheet has no tab named "Concept Mandate". The two likeliest sources are covered by this review, so nothing is missed:
| Source | Row 5 | Row 6 |
|---|---|---|
| **Mandatory NFR** tab | **NFR-05 Reliability:** multi-table writes are `@Transactional`; concurrency-sensitive rows use `@Version` or a DB constraint (proof: an integration test with concurrent requests) | **NFR-06 Data integrity:** money is `BigDecimal`/`DECIMAL(12,2)`; dates use `java.time` and are stored in UTC |
| **Capstone rubric** (criteria 5 and 6) | Coding best practices and standards (clean code, SOLID, patterns, Sonar rating A) | Core and modern Java usage (records, streams, `Optional`, `java.time`...) |
If your trainer means a different sheet, send me its rows 5 and 6 and I will adjust `code-review-checklist.md`.

## Files in this folder
| File | Purpose |
|---|---|
| `code-review-checklist.md` | What to check when reviewing a partner's service (layers, REST, validation, JPA, transactions, NFR-05/06) |
| `review-comments-log.md` | Record of the review comments I gave and received, and how each was resolved |
| `self-review-service1.md` | My own review of the Fashion Store Service 1 against the same checklist, with evidence and the gaps to close |
| `pull-request-template.md` | The text of the pull request (what / why / how tested) |

## Step by step
1. **Finish Service 1.** Use `self-review-service1.md`: close every unchecked item that applies to my service.
2. **Create a branch:** `git checkout -b feature/service1-build-day` and make small commits (one fix per commit).
3. **Push the branch** and open a pull request on GitHub using `pull-request-template.md`. Never commit directly to `main`.
4. **Swap with a partner.** Add them as a reviewer. Review their pull request with `code-review-checklist.md`:
   read the controller, service, repository, DTOs, tests and `pom.xml`, then run their tests.
5. **Write comments on GitHub** on the exact lines (Files changed tab > `+` on a line). Each comment says: what is wrong, why it matters, a suggestion.
   Use prefixes: `[must]` (blocks the merge), `[should]`, `[nit]`, `[question]`, `[praise]`.
6. **Record them** in `review-comments-log.md`.
7. **Resolve my comments:** fix each one in a new commit, reply on the comment ("fixed in abc1234"), then click **Resolve conversation**.
8. **Merge** when all conversations are resolved and the build is green.

## How to give a good review comment
| Weak | Good |
|---|---|
| "This is wrong." | `[must]` `OrderService.createOrder` saves the order before the payment succeeds. If payment fails, the order stays. Move the payment call before `save`, or rely on the `@Transactional` rollback and throw. |
| "Bad naming." | `[nit]` `x` in `findAll()` could be `product`, which reads better in the stream. |
| (nothing) | `[praise]` The price snapshot in `OrderItem` is a good design: old orders keep their price. |

## How to receive a review
Thank the reviewer, ask when a comment is unclear, fix or explain (never ignore), and keep each fix in its own commit.

## What to say in the interview
> "I do pair reviews with a checklist covering layers, REST rules, validation, transactions and data integrity. I give comments with a severity prefix, a reason and a suggestion, and I resolve each one in its own commit before merging."

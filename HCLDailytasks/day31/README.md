# Day 31: API Documentation (OpenAPI 3.0 / Swagger)

**Topics:** springdoc-openapi, `@Operation`, `@ApiResponse`, `@Schema`, examples, reading an OpenAPI spec,
contract-first vs code-first, validating the spec.
**Task:** add Swagger UI to the Books API with descriptions, examples and error responses; export `openapi.json` and
validate it in an online or command-line validator.
**Project task:** document all Fashion Store endpoints in Swagger with examples and error codes.
**Verification:** every endpoint is documented with examples.

## What I learned

### OpenAPI vs Swagger
- **OpenAPI** is the *specification*: a JSON/YAML file that describes an API (paths, methods, parameters, bodies, responses, schemas).
- **Swagger** is the *tooling* around it: **Swagger UI** (the interactive page), Swagger Editor, Swagger Codegen.
- **springdoc-openapi** reads the Spring controllers at startup and generates the spec automatically at `/v3/api-docs`
  and the UI at `/swagger-ui.html`.

### Reading an OpenAPI spec (the main parts)
```yaml
openapi: 3.0.1
info: { title: Books API, version: v1 }          # who/what/which version
paths:
  /api/v1/books/{id}:                            # a URL
    patch:                                       # an HTTP method on that URL
      summary: Partially update a book
      parameters: [ { name: id, in: path, required: true, schema: { type: integer } } ]
      requestBody: { content: { application/json: { schema: { $ref: '#/components/schemas/BookPatchRequest' } } } }
      responses:                                 # one entry per status code
        '200': { description: The updated book }
        '400': { description: Validation failed }
components:
  schemas:                                       # reusable data shapes (my DTOs)
    BookPatchRequest: { type: object, properties: { price: { type: number, example: 750.00 } } }
```

### Annotations used
| Annotation | Where | What it adds |
|---|---|---|
| `@Tag(name, description)` | controller class | Groups endpoints under a heading |
| `@Operation(summary, description)` | controller method | The title and explanation of one endpoint |
| `@ApiResponse(responseCode, description)` | controller method | Documents one status code |
| `@Parameter(description, example)` | method parameter | Describes a path or query parameter |
| `@Schema(description, example)` | DTO class or field | Describes a field and gives the example value shown in Swagger UI |

Validation annotations (`@NotBlank`, `@Size`, `@Min`...) are picked up automatically, so Swagger UI shows required fields and limits.

### Error responses without repeating annotations
`OpenApiConfig` has an `OpenApiCustomizer` bean that adds the standard `ProblemDetail` error responses, each with an example body, to every operation that can return them:

| Rule | Added response |
|---|---|
| operation has a request body | `400` validation failed, `415` unsupported content type |
| URL contains `{id}` | `404` not found |
| PUT, PATCH, or POST on `/books` | `409` duplicate ISBN |
| every operation | `500` unexpected error |

A response documented by hand with `@ApiResponse` is never overwritten.

### Contract-first vs code-first
| | Code-first (what I did) | Contract-first |
|---|---|---|
| Start with | Java controllers | The `openapi.yaml` file |
| Spec comes from | Generated from the code | Written by hand, code is generated or checked against it |
| Good for | Fast development, small teams | Many teams or clients agreeing on an API before coding |
| Risk | Docs can drift if annotations are forgotten | Extra work up front |
(Day 27's School Library API was contract-first: the `openapi.yaml` was designed before any code.)

## What I built
Day 30's validated Books API plus:
- `springdoc-openapi-starter-webmvc-ui` 3.1.1 dependency (the version line for Spring Boot 4).
- `config/OpenApiConfig`: API title/version/description and the error-response customizer.
- `@Tag` on both controllers, `@Operation` + `@ApiResponse` on all 10 endpoints, `@Parameter` on path variables.
- `@Schema(description, example)` on every DTO field, so the example bodies in Swagger UI are realistic.

## How to run, export and validate
1. Open `books-api` in IntelliJ and run `BooksApiApplication`.
2. Open **http://localhost:8080/swagger-ui.html**. Expand an endpoint, click **Try it out**, then **Execute**.
3. Export the spec. With the app running, in this folder:
   ```powershell
   .\export-openapi.ps1
   ```
   or `curl http://localhost:8080/v3/api-docs -o openapi.json`
4. Validate it (any one of these):
   - **Online:** open https://editor.swagger.io, paste the contents of `openapi.json`; errors show in the right panel.
   - **CLI:** `npx @redocly/cli lint openapi.json`
   - **CLI:** `npx @apidevtools/swagger-cli validate openapi.json`
5. Take a screenshot of the valid result.

## Applied to the Fashion Store project
`springdoc` is already in the project, so Swagger UI works at `http://localhost:8080/swagger-ui.html`. To document **all** endpoints
with descriptions, examples and error codes, use the files in `fashion-store-additions/`:
1. Copy `OpenApiConfig.java` into `Project/src/main/java/com/ecommerce/fashion_store/config/` (create the `config` package).
   It adds the API info and the standard error responses (400, 404, 409, 402, 500) with `ProblemDetail` examples to every endpoint.
2. Open `endpoint-annotations.md`. It lists a `@Tag` for each controller and a ready `@Operation` line for each of the 16 endpoints,
   plus `@Schema` examples for the main request DTOs. Paste them above the matching methods.
3. Run the app, open Swagger UI, check every endpoint has a summary, an example body, and its error codes.
4. Export `openapi.json` into `Project/docs/` and validate it as above.

## Key points to remember
- OpenAPI is the contract (a file). Swagger UI is just a viewer for it.
- Code-first means the spec is generated from the controllers, so keep `@Operation`/`@Schema` up to date.
- Document the error cases too: a client needs to know what 400, 404 and 409 mean for each endpoint.
- Validate the exported spec before sharing it.

## Add to this folder (deliverables)
`openapi.json` (exported from the running app), `output/` screenshots: `swagger-ui.png`, `try-it-out.png`, `error-example.png`, `validator-ok.png`.

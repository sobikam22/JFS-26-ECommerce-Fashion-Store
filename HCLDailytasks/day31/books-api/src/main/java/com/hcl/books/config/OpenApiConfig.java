package com.hcl.books.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.Example;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    // 1) Title, version and description shown at the top of Swagger UI
    @Bean
    public OpenAPI booksOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Books API")
                .version("v1")
                .description("Authors and books. Supports JSON and XML (Accept header), PUT vs PATCH, "
                        + "nested resource /authors/{id}/books, validation and RFC 9457 ProblemDetail errors."));
    }

    // 2) Adds the standard error responses (with examples) to every operation that can produce them,
    //    so each endpoint documents its error codes without repeating the same annotations 10 times.
    @Bean
    public OpenApiCustomizer standardErrorResponses() {
        return openApi -> openApi.getPaths().forEach((path, item) ->
                item.readOperationsMap().forEach((method, operation) -> addErrors(path, method, operation)));
    }

    private void addErrors(String path, PathItem.HttpMethod method, Operation operation) {
        ApiResponses responses = operation.getResponses();
        boolean hasBody = operation.getRequestBody() != null;
        boolean hasPathVariable = path.contains("{");

        if (hasBody) {
            add(responses, "400", "Validation failed or malformed request body",
                    problem(400, "Validation failed", "One or more fields are invalid.", path, true));
            add(responses, "415", "Unsupported Content-Type (use application/json or application/xml)",
                    problem(415, "Unsupported media type", "Send the body as application/json or application/xml.", path, false));
        }
        if (hasPathVariable) {
            add(responses, "404", "Resource not found",
                    problem(404, "Resource not found", "Book not found with id 999", path, false));
        }
        if (hasBody && (method == PathItem.HttpMethod.PUT || method == PathItem.HttpMethod.PATCH
                || (method == PathItem.HttpMethod.POST && path.endsWith("/books")))) {
            add(responses, "409", "Duplicate ISBN",
                    problem(409, "Duplicate resource", "A book with ISBN 9780134685991 already exists", path, false));
        }
        add(responses, "500", "Unexpected server error",
                problem(500, "Internal server error", "Something went wrong. Please try again later.", path, false));
    }

    // do not overwrite a response that was already documented with @ApiResponse
    private void add(ApiResponses responses, String code, String description, Example example) {
        if (responses.get(code) != null) {
            return;
        }
        MediaType mediaType = new MediaType().schema(problemSchema()).addExamples("example", example);
        responses.addApiResponse(code, new ApiResponse().description(description)
                .content(new Content().addMediaType("application/problem+json", mediaType)));
    }

    private ObjectSchema problemSchema() {
        return (ObjectSchema) new ObjectSchema()
                .addProperty("type", new StringSchema())
                .addProperty("title", new StringSchema())
                .addProperty("status", new IntegerSchema())
                .addProperty("detail", new StringSchema())
                .addProperty("instance", new StringSchema())
                .addProperty("timestamp", new StringSchema());
    }

    private Example problem(int status, String title, String detail, String instance, boolean withFieldErrors) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", "about:blank");
        body.put("title", title);
        body.put("status", status);
        body.put("detail", detail);
        body.put("instance", instance);
        body.put("timestamp", "2026-12-22T10:15:30.123456Z");
        if (withFieldErrors) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("field", "isbn");
            error.put("message", "Invalid ISBN: must be a valid ISBN-10 or ISBN-13 (the check digit is wrong)");
            error.put("rejectedValue", "123");
            body.put("errors", List.of(error));
        }
        return new Example().value(body);
    }
}

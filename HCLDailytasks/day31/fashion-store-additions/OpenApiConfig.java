package com.ecommerce.fashion_store.config;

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

    // Title, version and description shown at the top of Swagger UI
    @Bean
    public OpenAPI fashionStoreOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Fashion Store API")
                .version("v1")
                .description("Categories, products with size/colour variants, orders with a transactional checkout "
                        + "(stock check, shipping strategy, payment adapter) and a bestsellers report. "
                        + "Errors are returned as RFC 9457 ProblemDetail."));
    }

    // Adds the standard error responses, each with an example, to every operation that can produce them.
    // A response already documented with @ApiResponse is never overwritten.
    @Bean
    public OpenApiCustomizer standardErrorResponses() {
        return openApi -> openApi.getPaths().forEach((path, item) ->
                item.readOperationsMap().forEach((method, operation) -> addErrors(path, method, operation)));
    }

    private void addErrors(String path, PathItem.HttpMethod method, Operation operation) {
        ApiResponses responses = operation.getResponses();
        boolean hasBody = operation.getRequestBody() != null;
        boolean hasPathVariable = path.contains("{");
        boolean isCheckout = method == PathItem.HttpMethod.POST && path.endsWith("/orders");

        if (hasBody) {
            add(responses, "400", "Validation failed or malformed request body",
                    problem(400, "Validation failed", "One or more fields are invalid.", path, true));
        }
        if (hasPathVariable) {
            add(responses, "404", "Resource not found",
                    problem(404, "Resource not found", "Product not found with ID: 999", path, false));
        }
        if (isCheckout) {
            add(responses, "402", "Payment declined by the gateway",
                    problem(402, "Payment failed", "Card payment was declined.", path, false));
            add(responses, "409", "Not enough stock, or the stock changed while ordering",
                    problem(409, "Insufficient stock",
                            "Insufficient stock for SKU SH-001-M-SKY (Available: 3, Requested: 5)", path, false));
        } else if (path.contains("/variants") && hasBody) {
            add(responses, "409", "Duplicate SKU, or the variant was changed at the same time",
                    problem(409, "Duplicate resource", "A variant with SKU SH-001-M-SKY already exists", path, false));
        } else if (path.endsWith("/status") && hasBody) {
            add(responses, "409", "Status change not allowed",
                    problem(409, "Invalid status change", "Cannot change status from DELIVERED to PLACED", path, false));
        }
        add(responses, "500", "Unexpected server error",
                problem(500, "Internal server error", "Something went wrong. Please try again later.", path, false));
    }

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
            error.put("field", "sku");
            error.put("message", "SKU is required");
            body.put("errors", List.of(error));
        }
        return new Example().value(body);
    }
}

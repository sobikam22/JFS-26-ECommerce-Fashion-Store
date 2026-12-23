# Swagger annotations for the Fashion Store endpoints

Use after copying `OpenApiConfig.java` (it already adds the error responses 400, 402, 404, 409 and 500 with examples).
Imports needed in each controller:
```java
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
```

## 1. One `@Tag` above each controller class
```java
@Tag(name = "Categories", description = "Product categories (men, women, kids and their sub-categories)")   // CategoryController
@Tag(name = "Products",   description = "Catalogue: products, size/colour variants and stock")            // ProductController
@Tag(name = "Orders",     description = "Checkout (one transaction) and the order status flow")          // OrderController
@Tag(name = "Reports",    description = "Sales reports")                                                  // ReportController
```

## 2. One `@Operation` above each endpoint method
Find the method by its mapping and paste the line above it.

| Controller | Mapping | `@Operation` line |
|---|---|---|
| Category | `@PostMapping` | `@Operation(summary = "Create a category", description = "Optionally give a parentId to create a sub-category.")` |
| Category | `@GetMapping` | `@Operation(summary = "List all categories")` |
| Product | `@PostMapping` | `@Operation(summary = "Create a product with its variants", description = "Each variant has its own SKU, size, colour, price and stock.")` |
| Product | `@GetMapping` (search) | `@Operation(summary = "Search products", description = "Optional filters: categoryId, name, size, colour, minPrice, maxPrice. Supports page, pageSize and sort (name, createdAt). pageSize is 1 to 100, default 20.")` |
| Product | `@GetMapping("/{id}")` | `@Operation(summary = "Get one product with its variants", description = "Returns 404 for an unknown or deactivated product.")` |
| Product | `@PutMapping("/{id}")` | `@Operation(summary = "Replace product details (PUT)")` |
| Product | `@PatchMapping("/{id}")` | `@Operation(summary = "Partially update a product (PATCH)", description = "Send only the fields to change. Use active=true to restore a deactivated product.")` |
| Product | `@DeleteMapping("/{id}")` | `@Operation(summary = "Deactivate a product (soft delete)", description = "The product is hidden, not removed, so old orders stay valid.")` |
| Product | `@PostMapping("/{id}/variants")` | `@Operation(summary = "Add a variant to a product")` |
| Product | `@PutMapping("/{productId}/variants/{variantId}")` | `@Operation(summary = "Update a variant")` |
| Product | `@PatchMapping("/{productId}/variants/{variantId}/stock")` | `@Operation(summary = "Set the stock quantity of a variant", description = "Sets the shelf count to an exact number (a stock count).")` |
| Order | `@PostMapping` | `@Operation(summary = "Checkout: place an order", description = "One transaction: checks stock, reduces stock, calculates shipping (STANDARD or EXPRESS), charges payment (CARD or UPI) and saves the order. If anything fails, everything is rolled back.")` |
| Order | `@GetMapping("/{id}")` | `@Operation(summary = "Get one order")` |
| Order | `@GetMapping` | `@Operation(summary = "List orders", description = "Optionally filter by customerEmail.")` |
| Order | `@PatchMapping("/{id}/status")` | `@Operation(summary = "Change the order status", description = "Allowed flow: PLACED, PAID, SHIPPED, DELIVERED. Cancelling returns the stock.")` |
| Report | `@GetMapping("/bestsellers")` | `@Operation(summary = "Bestselling products", description = "Top products by units sold, counting PAID, SHIPPED and DELIVERED orders.")` |

(If your controller has the `@Valid @RequestBody` parameters, Swagger shows the request schema automatically.)

## 3. Examples: `@Schema` on the request DTO fields
The example values appear as the pre-filled body in Swagger UI "Try it out".
Add `import io.swagger.v3.oas.annotations.media.Schema;` and put one `@Schema` above each field you already have:
```java
// VariantRequestDTO
@Schema(description = "Unique stock code", example = "SH-001-M-SKY")  String sku,
@Schema(description = "Size", example = "M")                           String size,
@Schema(description = "Colour", example = "Sky Blue")                  String colour,
@Schema(description = "Price in rupees", example = "1099.00")          BigDecimal price,
@Schema(description = "Units in stock", example = "25")                Integer stockQty

// OrderRequestDTO
@Schema(example = "priya@example.com")                    String customerEmail,
@Schema(example = "12 Gandhi Road, Erode 638001")         String shippingAddress,
@Schema(description = "STANDARD (default) or EXPRESS", example = "EXPRESS") String shippingMethod,
@Schema(description = "CARD or UPI", example = "CARD")    String paymentMethod,

// OrderItemRequestDTO
@Schema(description = "Id of the variant to buy", example = "1") Long variantId,
@Schema(description = "How many", example = "2")                  Integer quantity
```
Do the same for `ProductRequestDTO` (name, description, categoryId) and `CategoryRequestDTO` (name, parentId).

## 4. Check
Run the app, open `http://localhost:8080/swagger-ui.html` and confirm, for **every** endpoint:
summary and description present, an example request body (for POST, PUT, PATCH), and the error codes listed
(400, 404, 409, 402 or 500 depending on the endpoint). Then export `openapi.json` and validate it.

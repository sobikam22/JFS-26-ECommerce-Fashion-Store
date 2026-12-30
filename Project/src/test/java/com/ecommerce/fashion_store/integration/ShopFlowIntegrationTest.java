package com.ecommerce.fashion_store.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// INTEGRATION TEST: the real application (controllers, services, JPA, validation, error handler)
// running against an in-memory H2 database ("test" profile), called through MockMvc.
// Nothing is mocked, so this proves the layers work TOGETHER, including the transaction rollback.
// (In Spring Boot 4, @SpringBootTest needs @AutoConfigureMockMvc to provide MockMvc.)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ShopFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // ---------- helpers: each test creates its own data with unique names/SKUs ----------

    private long createCategory(String name) throws Exception {
        String body = mockMvc.perform(post("/api/v1/categories").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private String createProduct(long categoryId, String name, String sku, String price, int stock) throws Exception {
        String json = """
                {
                  "name": "%s", "description": "Integration test product", "categoryId": %d,
                  "variants": [ { "sku": "%s", "size": "M", "colour": "Sky", "price": %s, "stockQty": %d } ]
                }
                """.formatted(name, categoryId, sku, price, stock);
        return mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
    }

    private long productId(String productJson) {
        return ((Number) JsonPath.read(productJson, "$.id")).longValue();
    }

    private long variantId(String productJson) {
        return ((Number) JsonPath.read(productJson, "$.variants[0].id")).longValue();
    }

    private String orderJson(long variantId, int quantity) {
        return """
                {
                  "customerEmail": "asha@example.com", "shippingAddress": "12 Gandhi Road, Erode",
                  "paymentMethod": "CARD",
                  "orderItems": [ { "variantId": %d, "quantity": %d } ]
                }
                """.formatted(variantId, quantity);
    }

    private void assertStock(long productId, int expectedStock) throws Exception {
        mockMvc.perform(get("/api/v1/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.variants[0].stockQty").value(expectedStock));
    }

    // ---------- the tests ----------

    @Test
    void checkout_createsTheOrder_andReducesStock() throws Exception {
        long category = createCategory("IT Flow Shirts");
        String product = createProduct(category, "Flow Shirt", "IT-001-M-AAA", "1000.00", 10);

        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson(variantId(product), 3)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderItems.length()").value(1))
                .andExpect(jsonPath("$.orderItems[0].quantity").value(3))
                .andExpect(jsonPath("$.orderItems[0].priceAtPurchase").value(1000.00))
                .andExpect(jsonPath("$.totalAmount").value(3000.00));      // 3 x 1000, free shipping above 1999

        assertStock(productId(product), 7);                                // 10 - 3
    }

    @Test
    void checkout_withMoreThanTheStock_returns409_andStockIsUnchanged() throws Exception {
        long category = createCategory("IT Stock Shirts");
        String product = createProduct(category, "Stock Shirt", "IT-002-M-BBB", "500.00", 2);

        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson(variantId(product), 5)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Insufficient stock"));

        assertStock(productId(product), 2);
    }

    // THE KEY TEST: the card gateway declines amounts above 1,00,000 rupees.
    // The stock was already reduced inside the transaction, and the rollback must put it back.
    @Test
    void checkout_whenPaymentIsDeclined_returns402_andTheTransactionRollsBack() throws Exception {
        long category = createCategory("IT Payment Shirts");
        String product = createProduct(category, "Pricey Shirt", "IT-003-M-CCC", "60000.00", 5);

        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson(variantId(product), 2)))             // 2 x 60000 = 120000 > limit
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.title").value("Payment failed"));

        assertStock(productId(product), 5);                                     // rolled back
        mockMvc.perform(get("/api/v1/orders").param("customerEmail", "asha@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.totalAmount > 100000)]").isEmpty()); // no order was saved
    }

    @Test
    void searchProducts_findsTheProductByName_withPaging() throws Exception {
        long category = createCategory("IT Search Kurtas");
        createProduct(category, "Zebrastripe Kurta", "IT-004-M-DDD", "1500.00", 4);

        mockMvc.perform(get("/api/v1/products").param("name", "zebrastripe").param("page", "0").param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Zebrastripe Kurta"))
                .andExpect(jsonPath("$.pageSize").value(5));
    }

    @Test
    void searchProducts_withAPageSizeOverTheLimit_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("pageSize", "1000"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"));
    }

    @Test
    void createProduct_withInvalidBody_returns400_withFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"name\": \"\", \"variants\": [] }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.categoryId").exists())
                .andExpect(jsonPath("$.errors.variants").exists());
    }

    @Test
    void getUnknownProduct_returns404_problemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/products/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"));
    }
}

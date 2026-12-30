package com.ecommerce.fashion_store.controller;

import com.ecommerce.fashion_store.dto.PageResponseDTO;
import com.ecommerce.fashion_store.dto.ProductResponseDTO;
import com.ecommerce.fashion_store.dto.ProductSearchCriteria;
import com.ecommerce.fashion_store.dto.VariantResponseDTO;
import com.ecommerce.fashion_store.exception.ResourceNotFoundException;
import com.ecommerce.fashion_store.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @WebMvcTest loads ONLY the web layer (controller + GlobalExceptionHandler + JSON + validation).
// The service is replaced by a Mockito mock (@MockitoBean), so no database is needed and the test is fast.
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    private static final String VALID_PRODUCT_JSON = """
            {
              "name": "Slim Fit Shirt",
              "description": "Cotton shirt",
              "categoryId": 2,
              "variants": [
                { "sku": "SH-001-M-SKY", "size": "M", "colour": "Sky", "price": 999.00, "stockQty": 10 }
              ]
            }
            """;

    private ProductResponseDTO sampleProduct() {
        VariantResponseDTO variant = new VariantResponseDTO(1L, "SH-001-M-SKY", "M", "Sky", new BigDecimal("999.00"), 10);
        return new ProductResponseDTO(1L, "Slim Fit Shirt", "Cotton shirt", 2L, "Shirts", true, List.of(variant));
    }

    @Test
    void createProduct_withValidBody_returns201AndTheProduct() throws Exception {
        when(productService.createProduct(any())).thenReturn(sampleProduct());

        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(VALID_PRODUCT_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Slim Fit Shirt"))
                .andExpect(jsonPath("$.variants[0].sku").value("SH-001-M-SKY"));
    }

    @Test
    void createProduct_withBlankName_returns400WithFieldError() throws Exception {
        String invalid = VALID_PRODUCT_JSON.replace("\"Slim Fit Shirt\"", "\"\"");

        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").value("Name is required"));
    }

    @Test
    void createProduct_withMalformedJson_returns400_notA500() throws Exception {
        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content("{ \"name\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Malformed request"));
    }

    @Test
    void getProduct_whenFound_returns200() throws Exception {
        when(productService.getProductById(1L)).thenReturn(sampleProduct());

        mockMvc.perform(get("/api/v1/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryName").value("Shirts"))
                .andExpect(jsonPath("$.variants[0].stockQty").value(10));
    }

    @Test
    void getProduct_whenMissing_returns404ProblemDetail() throws Exception {
        when(productService.getProductById(99L)).thenThrow(new ResourceNotFoundException("Product not found with ID: 99"));

        mockMvc.perform(get("/api/v1/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"))
                .andExpect(jsonPath("$.detail").value("Product not found with ID: 99"));
    }

    @Test
    void getProduct_withNonNumericId_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/products/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid parameter"));
    }

    @Test
    void searchProducts_usesDefaultPaging_andReturnsAPage() throws Exception {
        PageResponseDTO<ProductResponseDTO> page = new PageResponseDTO<>(List.of(sampleProduct()), 0, 20, 1L, 1);
        when(productService.searchProducts(any(ProductSearchCriteria.class), eq(0), eq(20), eq("name,asc"))).thenReturn(page);

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Slim Fit Shirt"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.pageSize").value(20));
    }

    @Test
    void deleteProduct_returns204_andCallsTheService() throws Exception {
        mockMvc.perform(delete("/api/v1/products/1"))
                .andExpect(status().isNoContent());

        verify(productService).deactivateProduct(1L);
    }
}

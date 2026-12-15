package com.ecommerce.fashion_store.controller;

import com.ecommerce.fashion_store.dto.ProductPatchDTO;
import com.ecommerce.fashion_store.dto.ProductRequestDTO;
import com.ecommerce.fashion_store.dto.ProductResponseDTO;
import com.ecommerce.fashion_store.dto.ProductUpdateDTO;
import com.ecommerce.fashion_store.dto.StockUpdateDTO;
import com.ecommerce.fashion_store.dto.VariantRequestDTO;
import com.ecommerce.fashion_store.dto.VariantResponseDTO;
import com.ecommerce.fashion_store.dto.VariantUpdateDTO;
import com.ecommerce.fashion_store.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(@Valid @RequestBody ProductRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request));
    }

    // Optional filter: GET /api/v1/products?categoryId=2
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts(
            @RequestParam(required = false) Long categoryId) {
        return ResponseEntity.ok(productService.getAllProducts(categoryId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDTO>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(productService.searchByName(name));
    }

    // PUT replaces the editable fields (all required).
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(@PathVariable Long id,
                                                            @Valid @RequestBody ProductUpdateDTO request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    // PATCH changes only the fields that are sent.
    @PatchMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> patchProduct(@PathVariable Long id,
                                                           @Valid @RequestBody ProductPatchDTO request) {
        return ResponseEntity.ok(productService.patchProduct(id, request));
    }

    // Soft delete. 204 No Content means "done, nothing to send back".
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deactivateProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/variants")
    public ResponseEntity<VariantResponseDTO> addVariant(@PathVariable Long id,
                                                         @Valid @RequestBody VariantRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.addVariant(id, request));
    }

    @PutMapping("/{productId}/variants/{variantId}")
    public ResponseEntity<VariantResponseDTO> updateVariant(@PathVariable Long productId,
                                                            @PathVariable Long variantId,
                                                            @Valid @RequestBody VariantUpdateDTO request) {
        return ResponseEntity.ok(productService.updateVariant(productId, variantId, request));
    }

    // Sets the shelf quantity to an exact number (a stock count).
    @PatchMapping("/{productId}/variants/{variantId}/stock")
    public ResponseEntity<VariantResponseDTO> updateStock(@PathVariable Long productId,
                                                          @PathVariable Long variantId,
                                                          @Valid @RequestBody StockUpdateDTO request) {
        return ResponseEntity.ok(productService.updateStock(productId, variantId, request));
    }
}

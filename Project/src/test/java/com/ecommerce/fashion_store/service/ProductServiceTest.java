package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.dto.ProductRequestDTO;
import com.ecommerce.fashion_store.dto.ProductResponseDTO;
import com.ecommerce.fashion_store.dto.VariantRequestDTO;
import com.ecommerce.fashion_store.exception.DuplicateResourceException;
import com.ecommerce.fashion_store.exception.ResourceNotFoundException;
import com.ecommerce.fashion_store.model.Category;
import com.ecommerce.fashion_store.model.Product;
import com.ecommerce.fashion_store.model.Variant;
import com.ecommerce.fashion_store.repository.CategoryRepository;
import com.ecommerce.fashion_store.repository.ProductRepository;
import com.ecommerce.fashion_store.repository.VariantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private VariantRepository variantRepository;

    @InjectMocks
    private ProductService productService;

    private VariantRequestDTO variantRequest(String sku, String size) {
        return new VariantRequestDTO(sku, size, "Blue", new BigDecimal("1099.00"), 10);
    }

    private ProductRequestDTO productRequest(VariantRequestDTO... variants) {
        return new ProductRequestDTO("Slim Fit Shirt", "Cotton", 2L, List.of(variants));
    }

    @Test
    void createProduct_savesProductWithItsVariants() {
        Category shirts = new Category("Shirts", null);
        shirts.setId(2L);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(shirts));
        when(variantRepository.findBySku(any())).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductResponseDTO response = productService.createProduct(
                productRequest(variantRequest("SH-M", "M"), variantRequest("SH-L", "L")));

        assertThat(response.categoryName()).isEqualTo("Shirts");
        assertThat(response.variants()).hasSize(2);
        assertThat(response.variants().get(0).sku()).isEqualTo("SH-M");
        assertThat(response.active()).isTrue();
    }

    @Test
    void createProduct_whenCategoryMissing_throwsNotFound() {
        when(categoryRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.createProduct(productRequest(variantRequest("SH-M", "M"))))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void createProduct_whenSkuAlreadyExists_throwsDuplicate() {
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(new Category("Shirts", null)));
        when(variantRepository.findBySku("SH-M")).thenReturn(Optional.of(new Variant()));

        assertThatThrownBy(() -> productService.createProduct(productRequest(variantRequest("SH-M", "M"))))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("SH-M");

        verify(productRepository, never()).save(any());
    }

    @Test
    void createProduct_whenSameSkuTwiceInRequest_throwsDuplicate() {
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(new Category("Shirts", null)));
        when(variantRepository.findBySku("SH-M")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.createProduct(
                productRequest(variantRequest("SH-M", "M"), variantRequest("SH-M", "L"))))
                .isInstanceOf(DuplicateResourceException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void getProductById_whenMissing_throwsNotFound() {
        when(productRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

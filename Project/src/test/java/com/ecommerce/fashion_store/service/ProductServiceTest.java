package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.dto.PageResponseDTO;
import com.ecommerce.fashion_store.dto.ProductPatchDTO;
import com.ecommerce.fashion_store.dto.ProductRequestDTO;
import com.ecommerce.fashion_store.dto.ProductResponseDTO;
import com.ecommerce.fashion_store.dto.ProductSearchCriteria;
import com.ecommerce.fashion_store.dto.ProductUpdateDTO;
import com.ecommerce.fashion_store.dto.StockUpdateDTO;
import com.ecommerce.fashion_store.dto.VariantRequestDTO;
import com.ecommerce.fashion_store.dto.VariantResponseDTO;
import com.ecommerce.fashion_store.dto.VariantUpdateDTO;
import com.ecommerce.fashion_store.exception.BadRequestException;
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
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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

    // ---------- helpers ----------

    private Category category(long id, String name) {
        Category c = new Category(name, null);
        c.setId(id);
        return c;
    }

    private VariantRequestDTO variantRequest(String sku, String size) {
        return new VariantRequestDTO(sku, size, "Blue", new BigDecimal("1099.00"), 10);
    }

    private ProductRequestDTO productRequest(VariantRequestDTO... variants) {
        return new ProductRequestDTO("Slim Fit Shirt", "Cotton", 2L, List.of(variants));
    }

    // A product that already exists, with two variants M/Blue (id 11) and L/Blue (id 12).
    private Product existingProduct() {
        Product p = new Product("Slim Fit Shirt", "Cotton", category(2L, "Shirts"));
        p.setId(1L);
        Variant m = new Variant(p, "SH-M", "M", "Blue", new BigDecimal("1099.00"), 10);
        m.setId(11L);
        Variant l = new Variant(p, "SH-L", "L", "Blue", new BigDecimal("1099.00"), 5);
        l.setId(12L);
        p.addVariant(m);
        p.addVariant(l);
        return p;
    }

    // ---------- create ----------

    @Test
    void createProduct_savesProductWithItsVariants() {
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category(2L, "Shirts")));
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
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category(2L, "Shirts")));
        when(variantRepository.findBySku("SH-M")).thenReturn(Optional.of(new Variant()));

        assertThatThrownBy(() -> productService.createProduct(productRequest(variantRequest("SH-M", "M"))))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("SH-M");

        verify(productRepository, never()).save(any());
    }

    @Test
    void createProduct_whenSameSkuTwiceInRequest_throwsDuplicate() {
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category(2L, "Shirts")));
        when(variantRepository.findBySku("SH-M")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.createProduct(
                productRequest(variantRequest("SH-M", "M"), variantRequest("SH-M", "L"))))
                .isInstanceOf(DuplicateResourceException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void createProduct_whenSameSizeAndColourTwice_throwsDuplicate() {
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category(2L, "Shirts")));
        when(variantRepository.findBySku("SH-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.createProduct(
                productRequest(variantRequest("SH-1", "M"), variantRequest("SH-2", "m"))))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Size/colour");

        verify(productRepository, never()).save(any());
    }

    // ---------- read ----------

    @Test
    void getProductById_whenMissing_throwsNotFound() {
        when(productRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getProductById_whenDeactivated_isHiddenFromCustomers() {
        Product p = existingProduct();
        p.setActive(false);
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));

        assertThatThrownBy(() -> productService.getProductById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------- search: filters, paging, sorting ----------

    private ProductSearchCriteria noFilters() {
        return new ProductSearchCriteria(null, null, null, null, null, null);
    }

    @Test
    void search_returnsTheItemsAndWhereWeAreInTheList() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "name"));
        when(productRepository.search(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(existingProduct()), pageable, 1));

        PageResponseDTO<ProductResponseDTO> result = productService.searchProducts(noFilters(), 0, 20, "name,asc");

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).variants()).hasSize(2);
        assertThat(result.page()).isEqualTo(0);
        assertThat(result.pageSize()).isEqualTo(20);
        assertThat(result.totalElements()).isEqualTo(1L);
        assertThat(result.totalPages()).isEqualTo(1);
    }

    @Test
    void search_buildsTheRequestedPageAndSort() {
        when(productRepository.search(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(2, 5), 0));
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);

        productService.searchProducts(noFilters(), 2, 5, "createdAt,desc");

        verify(productRepository).search(any(), any(), any(), any(), any(), any(), captor.capture());
        assertThat(captor.getValue().getPageNumber()).isEqualTo(2);
        assertThat(captor.getValue().getPageSize()).isEqualTo(5);
        assertThat(captor.getValue().getSort().toString()).isEqualTo("createdAt: DESC");
    }

    @Test
    void search_withoutASort_sortsByNameAscending() {
        when(productRepository.search(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);

        productService.searchProducts(noFilters(), 0, 20, null);

        verify(productRepository).search(any(), any(), any(), any(), any(), any(), captor.capture());
        assertThat(captor.getValue().getSort().toString()).isEqualTo("name: ASC");
    }

    @Test
    void search_passesEveryFilterToTheRepository() {
        when(productRepository.search(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));

        productService.searchProducts(new ProductSearchCriteria(
                2L, " shirt ", "M", "Blue", new BigDecimal("500"), new BigDecimal("2000")), 0, 20, "name,asc");

        verify(productRepository).search(eq(2L), eq("shirt"), eq("M"), eq("Blue"),
                eq(new BigDecimal("500")), eq(new BigDecimal("2000")), any());
    }

    @Test
    void search_treatsBlankTextFiltersAsNoFilter() {
        when(productRepository.search(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));

        productService.searchProducts(new ProductSearchCriteria(null, "  ", "", " ", null, null), 0, 20, "name,asc");

        verify(productRepository).search(isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), any());
    }

    @Test
    void search_rejectsBadPaging_beforeTouchingTheDatabase() {
        assertThatThrownBy(() -> productService.searchProducts(noFilters(), -1, 20, "name,asc"))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> productService.searchProducts(noFilters(), 0, 0, "name,asc"))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> productService.searchProducts(noFilters(), 0, 101, "name,asc"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("100");

        verify(productRepository, never()).search(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void search_rejectsMinPriceAboveMaxPrice() {
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, new BigDecimal("900"), new BigDecimal("100"));

        assertThatThrownBy(() -> productService.searchProducts(criteria, 0, 20, "name,asc"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("minPrice");
    }

    @Test
    void search_rejectsUnknownSortFieldOrDirection() {
        assertThatThrownBy(() -> productService.searchProducts(noFilters(), 0, 20, "price,asc"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("price");
        assertThatThrownBy(() -> productService.searchProducts(noFilters(), 0, 20, "name,sideways"))
                .isInstanceOf(BadRequestException.class);
    }

    // ---------- PUT / PATCH / DELETE on the product ----------

    @Test
    void updateProduct_replacesNameDescriptionAndCategory() {
        Product p = existingProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(categoryRepository.findById(3L)).thenReturn(Optional.of(category(3L, "Formal Wear")));

        ProductResponseDTO response = productService.updateProduct(1L,
                new ProductUpdateDTO("Formal Shirt", "Crisp cotton", 3L));

        assertThat(response.name()).isEqualTo("Formal Shirt");
        assertThat(response.description()).isEqualTo("Crisp cotton");
        assertThat(response.categoryName()).isEqualTo("Formal Wear");
        assertThat(response.variants()).hasSize(2);
    }

    @Test
    void updateProduct_whenCategoryMissing_throwsNotFound_andChangesNothing() {
        Product p = existingProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct(1L, new ProductUpdateDTO("X", "Y", 99L)))
                .isInstanceOf(ResourceNotFoundException.class);

        assertThat(p.getName()).isEqualTo("Slim Fit Shirt");
        assertThat(p.getDescription()).isEqualTo("Cotton");
    }

    @Test
    void patchProduct_changesOnlyTheFieldsThatWereSent() {
        Product p = existingProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));

        ProductResponseDTO response = productService.patchProduct(1L,
                new ProductPatchDTO("Renamed Shirt", null, null, null));

        assertThat(response.name()).isEqualTo("Renamed Shirt");
        assertThat(response.description()).isEqualTo("Cotton");     // untouched
        assertThat(response.categoryName()).isEqualTo("Shirts");    // untouched
        assertThat(response.active()).isTrue();                     // untouched
    }

    @Test
    void patchProduct_canHideAndRestoreAProduct() {
        Product p = existingProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));

        assertThat(productService.patchProduct(1L, new ProductPatchDTO(null, null, null, false)).active()).isFalse();
        assertThat(productService.patchProduct(1L, new ProductPatchDTO(null, null, null, true)).active()).isTrue();
    }

    @Test
    void patchProduct_whenCategoryMissing_throwsNotFound_andChangesNothing() {
        Product p = existingProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.patchProduct(1L, new ProductPatchDTO("Renamed", null, 99L, null)))
                .isInstanceOf(ResourceNotFoundException.class);

        assertThat(p.getName()).isEqualTo("Slim Fit Shirt");
    }

    @Test
    void patchProduct_withBlankName_isABadRequest() {
        Product p = existingProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));

        assertThatThrownBy(() -> productService.patchProduct(1L, new ProductPatchDTO("  ", null, null, null)))
                .isInstanceOf(BadRequestException.class);

        assertThat(p.getName()).isEqualTo("Slim Fit Shirt");
    }

    @Test
    void deactivateProduct_hidesIt_andDoingItTwiceIsHarmless() {
        Product p = existingProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));

        productService.deactivateProduct(1L);
        productService.deactivateProduct(1L);

        assertThat(p.isActive()).isFalse();
        assertThat(p.getVariants()).hasSize(2);   // nothing was deleted
    }

    @Test
    void deactivateProduct_whenMissing_throwsNotFound() {
        when(productRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.deactivateProduct(9L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------- variants ----------

    @Test
    void addVariant_withAnExistingSizeAndColour_throwsDuplicate() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct()));
        when(variantRepository.findBySku("SH-NEW")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.addVariant(1L, variantRequest("SH-NEW", "M")))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("M/Blue");

        verify(variantRepository, never()).save(any());
    }

    @Test
    void addVariant_withNewSizeOrColour_isSaved() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct()));
        when(variantRepository.findBySku("SH-XL")).thenReturn(Optional.empty());
        when(variantRepository.save(any(Variant.class))).thenAnswer(inv -> inv.getArgument(0));

        VariantResponseDTO response = productService.addVariant(1L, variantRequest("SH-XL", "XL"));

        assertThat(response.size()).isEqualTo("XL");
        assertThat(response.sku()).isEqualTo("SH-XL");
    }

    @Test
    void updateVariant_changesSizeColourAndPrice_butNotStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct()));

        VariantResponseDTO response = productService.updateVariant(1L, 11L,
                new VariantUpdateDTO("XL", "Black", new BigDecimal("1299.00")));

        assertThat(response.size()).isEqualTo("XL");
        assertThat(response.colour()).isEqualTo("Black");
        assertThat(response.price()).isEqualByComparingTo("1299.00");
        assertThat(response.stockQty()).isEqualTo(10);
        assertThat(response.sku()).isEqualTo("SH-M");
    }

    @Test
    void updateVariant_keepingItsOwnSizeAndColour_isFine() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct()));

        VariantResponseDTO response = productService.updateVariant(1L, 11L,
                new VariantUpdateDTO("M", "Blue", new BigDecimal("999.00")));

        assertThat(response.price()).isEqualByComparingTo("999.00");
    }

    @Test
    void updateVariant_toAnotherVariantsSizeAndColour_throwsDuplicate() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct()));

        assertThatThrownBy(() -> productService.updateVariant(1L, 11L,
                new VariantUpdateDTO("L", "blue", new BigDecimal("1099.00"))))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void updateVariant_thatBelongsToAnotherProduct_isNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct()));

        assertThatThrownBy(() -> productService.updateVariant(1L, 999L,
                new VariantUpdateDTO("M", "Blue", new BigDecimal("1099.00"))))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateStock_setsTheExactQuantity() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct()));

        VariantResponseDTO response = productService.updateStock(1L, 12L, new StockUpdateDTO(40));

        assertThat(response.stockQty()).isEqualTo(40);
    }

    @Test
    void updateStock_whenVariantMissing_throwsNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct()));

        assertThatThrownBy(() -> productService.updateStock(1L, 999L, new StockUpdateDTO(5)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

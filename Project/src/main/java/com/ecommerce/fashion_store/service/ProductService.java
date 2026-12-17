package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.constants.StoreConstants;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final VariantRepository variantRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          VariantRepository variantRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.variantRepository = variantRepository;
    }

    // ------------------------------------------------------------------
    // Create
    // ------------------------------------------------------------------

    // Product and its variants are saved together: if one variant is invalid, nothing is saved.
    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        Category category = findCategory(request.categoryId());

        Set<String> skusInRequest = new HashSet<>();
        Set<String> combosInRequest = new HashSet<>();
        for (VariantRequestDTO v : request.variants()) {
            if (!skusInRequest.add(v.sku())) {
                throw new DuplicateResourceException("SKU appears twice in the request: " + v.sku());
            }
            if (!combosInRequest.add(comboKey(v.size(), v.colour()))) {
                throw new DuplicateResourceException(
                        "Size/colour appears twice in the request: " + v.size() + "/" + v.colour());
            }
            ensureSkuIsFree(v.sku());
        }

        Product product = new Product(request.name(), request.description(), category);
        for (VariantRequestDTO v : request.variants()) {
            product.addVariant(toVariant(product, v));
        }
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public VariantResponseDTO addVariant(Long productId, VariantRequestDTO request) {
        Product product = findProduct(productId);
        ensureSkuIsFree(request.sku());
        ensureSizeColourFree(product, request.size(), request.colour(), null);

        Variant variant = toVariant(product, request);
        product.addVariant(variant);
        // Saved through its own repository so the new row gets its id right away.
        return toVariantResponse(variantRepository.save(variant));
    }

    // ------------------------------------------------------------------
    // Read (customers only ever see ACTIVE products)
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {
        Product product = findProduct(id);
        if (!product.isActive()) {
            throw new ResourceNotFoundException("Product not found with ID: " + id);
        }
        return toResponse(product);
    }

    // Customers search by any mix of filters, one page at a time.
    @Transactional(readOnly = true)
    public PageResponseDTO<ProductResponseDTO> searchProducts(ProductSearchCriteria criteria,
                                                              int page, int pageSize, String sort) {
        if (page < 0) {
            throw new BadRequestException("page must be 0 or more");
        }
        if (pageSize < 1 || pageSize > StoreConstants.MAX_PAGE_SIZE) {
            throw new BadRequestException("pageSize must be between 1 and " + StoreConstants.MAX_PAGE_SIZE);
        }
        if (criteria.minPrice() != null && criteria.maxPrice() != null
                && criteria.minPrice().compareTo(criteria.maxPrice()) > 0) {
            throw new BadRequestException("minPrice must not be greater than maxPrice");
        }

        Pageable pageable = PageRequest.of(page, pageSize, parseSort(sort));

        Page<Product> result = productRepository.search(
                criteria.categoryId(),
                blankToNull(criteria.name()),
                blankToNull(criteria.size()),
                blankToNull(criteria.colour()),
                criteria.minPrice(),
                criteria.maxPrice(),
                pageable);

        return PageResponseDTO.of(result.map(this::toResponse));
    }

    // ------------------------------------------------------------------
    // Update: PUT (replace), PATCH (partial), DELETE (soft)
    // ------------------------------------------------------------------

    // The product is a MANAGED entity inside the transaction, so changing it is enough:
    // JPA writes the change at commit ("dirty checking"). No save() call is needed.
    @Transactional
    public ProductResponseDTO updateProduct(Long id, ProductUpdateDTO request) {
        Product product = findProduct(id);
        Category category = findCategory(request.categoryId());   // look everything up first ...

        product.setName(request.name());                          // ... then change the product
        product.setDescription(request.description());
        product.setCategory(category);
        return toResponse(product);
    }

    @Transactional
    public ProductResponseDTO patchProduct(Long id, ProductPatchDTO request) {
        Product product = findProduct(id);

        // Check and look up everything first, so a bad request changes nothing.
        if (request.name() != null && request.name().isBlank()) {
            throw new BadRequestException("Name must not be blank");
        }
        Category category = request.categoryId() == null ? null : findCategory(request.categoryId());

        if (request.name() != null) {
            product.setName(request.name());
        }
        if (request.description() != null) {
            product.setDescription(request.description());
        }
        if (category != null) {
            product.setCategory(category);
        }
        if (request.active() != null) {
            product.setActive(request.active());
        }
        return toResponse(product);
    }

    // Soft delete: the row stays, because old orders still point at its variants.
    // Calling it twice is harmless (idempotent).
    @Transactional
    public void deactivateProduct(Long id) {
        findProduct(id).setActive(false);
    }

    @Transactional
    public VariantResponseDTO updateVariant(Long productId, Long variantId, VariantUpdateDTO request) {
        Product product = findProduct(productId);
        Variant variant = findVariantOf(product, variantId);
        ensureSizeColourFree(product, request.size(), request.colour(), variant);

        // Changing the price does not touch old orders: each order item keeps its own price snapshot.
        variant.setSize(request.size());
        variant.setColour(request.colour());
        variant.setPrice(request.price());
        return toVariantResponse(variant);
    }

    @Transactional
    public VariantResponseDTO updateStock(Long productId, Long variantId, StockUpdateDTO request) {
        Variant variant = findVariantOf(findProduct(productId), variantId);
        variant.replaceStock(request.stockQty());
        return toVariantResponse(variant);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    // "name,desc" -> Sort. Only whitelisted fields are accepted.
    private Sort parseSort(String sort) {
        String text = (sort == null || sort.isBlank()) ? "name,asc" : sort;
        String[] parts = text.split(",");

        String field = parts[0].trim();
        if (!StoreConstants.PRODUCT_SORT_FIELDS.contains(field)) {
            throw new BadRequestException("Cannot sort by " + field
                    + ". Use one of " + StoreConstants.PRODUCT_SORT_FIELDS);
        }

        Sort.Direction direction = Sort.Direction.ASC;
        if (parts.length > 1) {
            String d = parts[1].trim();
            if (d.equalsIgnoreCase("desc")) {
                direction = Sort.Direction.DESC;
            } else if (!d.equalsIgnoreCase("asc")) {
                throw new BadRequestException("Sort direction must be asc or desc");
            }
        }
        return Sort.by(direction, field);
    }

    private String blankToNull(String text) {
        return (text == null || text.isBlank()) ? null : text.trim();
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
    }

    // Looks only inside THIS product's variants, so /products/1/variants/99 cannot reach another product's variant.
    private Variant findVariantOf(Product product, Long variantId) {
        return product.getVariants().stream()
                .filter(v -> variantId.equals(v.getId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Variant " + variantId + " not found in product " + product.getId()));
    }

    private void ensureSkuIsFree(String sku) {
        if (variantRepository.findBySku(sku).isPresent()) {
            throw new DuplicateResourceException("SKU already exists: " + sku);
        }
    }

    // A product may not have two variants with the same size AND colour. "ignore" is the variant being edited.
    private void ensureSizeColourFree(Product product, String size, String colour, Variant ignore) {
        boolean taken = product.getVariants().stream()
                .filter(v -> v != ignore)
                .anyMatch(v -> v.getSize().equalsIgnoreCase(size) && v.getColour().equalsIgnoreCase(colour));
        if (taken) {
            throw new DuplicateResourceException("This product already has a " + size + "/" + colour + " variant");
        }
    }

    private String comboKey(String size, String colour) {
        return size.trim().toLowerCase() + "|" + colour.trim().toLowerCase();
    }

    private Variant toVariant(Product product, VariantRequestDTO v) {
        return new Variant(product, v.sku(), v.size(), v.colour(), v.price(), v.stockQty());
    }

    private VariantResponseDTO toVariantResponse(Variant v) {
        return new VariantResponseDTO(v.getId(), v.getSku(), v.getSize(), v.getColour(), v.getPrice(), v.getStockQty());
    }

    private ProductResponseDTO toResponse(Product p) {
        List<VariantResponseDTO> variants = p.getVariants().stream().map(this::toVariantResponse).toList();
        return new ProductResponseDTO(p.getId(), p.getName(), p.getDescription(),
                p.getCategory().getId(), p.getCategory().getName(), p.isActive(), variants);
    }
}

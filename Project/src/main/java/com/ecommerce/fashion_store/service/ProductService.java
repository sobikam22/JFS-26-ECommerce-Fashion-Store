package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.dto.ProductRequestDTO;
import com.ecommerce.fashion_store.dto.ProductResponseDTO;
import com.ecommerce.fashion_store.dto.VariantRequestDTO;
import com.ecommerce.fashion_store.dto.VariantResponseDTO;
import com.ecommerce.fashion_store.exception.DuplicateResourceException;
import com.ecommerce.fashion_store.exception.ResourceNotFoundException;
import com.ecommerce.fashion_store.model.Category;
import com.ecommerce.fashion_store.model.Product;
import com.ecommerce.fashion_store.model.Variant;
import com.ecommerce.fashion_store.repository.CategoryRepository;
import com.ecommerce.fashion_store.repository.ProductRepository;
import com.ecommerce.fashion_store.repository.VariantRepository;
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

    // Product and its variants are saved together: if one variant is invalid, nothing is saved.
    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with ID: " + request.categoryId()));

        Set<String> skusInRequest = new HashSet<>();
        for (VariantRequestDTO v : request.variants()) {
            if (!skusInRequest.add(v.sku())) {
                throw new DuplicateResourceException("SKU appears twice in the request: " + v.sku());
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

        Variant variant = toVariant(product, request);
        product.addVariant(variant);
        // Saved through its own repository so the new row gets its id right away.
        return toVariantResponse(variantRepository.save(variant));
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {
        return toResponse(findProduct(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getAllProducts(Long categoryId) {
        List<Product> products = categoryId == null
                ? productRepository.findAll()
                : productRepository.findByCategoryId(categoryId);
        return products.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> searchByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name).stream().map(this::toResponse).toList();
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    private void ensureSkuIsFree(String sku) {
        if (variantRepository.findBySku(sku).isPresent()) {
            throw new DuplicateResourceException("SKU already exists: " + sku);
        }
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

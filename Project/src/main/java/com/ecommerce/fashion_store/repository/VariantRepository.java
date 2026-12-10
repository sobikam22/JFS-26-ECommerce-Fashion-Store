package com.ecommerce.fashion_store.repository;

import com.ecommerce.fashion_store.model.Variant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VariantRepository extends JpaRepository<Variant, Long> {

    // "ProductId" is read as product.id, so Spring builds the query for you.
    List<Variant> findByProductId(Long productId);

    Optional<Variant> findBySku(String sku);
}

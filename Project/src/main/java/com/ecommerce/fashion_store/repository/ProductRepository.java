package com.ecommerce.fashion_store.repository;

import com.ecommerce.fashion_store.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // One query for every filter combination. A null parameter means "do not filter on this".
    // A product matches when it is active AND at least one of its variants fits the size, colour and price.
    // The Pageable adds LIMIT, OFFSET and ORDER BY, and Spring runs a second COUNT query for the totals.
    @Query("""
            select p from Product p
            where p.active = true
              and (:categoryId is null or p.category.id = :categoryId)
              and (:name is null or lower(p.name) like lower(concat('%', :name, '%')))
              and exists (
                    select 1 from Variant v
                    where v.product = p
                      and (:size is null or lower(v.size) = lower(:size))
                      and (:colour is null or lower(v.colour) = lower(:colour))
                      and (:minPrice is null or v.price >= :minPrice)
                      and (:maxPrice is null or v.price <= :maxPrice))
            """)
    Page<Product> search(@Param("categoryId") Long categoryId,
                         @Param("name") String name,
                         @Param("size") String size,
                         @Param("colour") String colour,
                         @Param("minPrice") BigDecimal minPrice,
                         @Param("maxPrice") BigDecimal maxPrice,
                         Pageable pageable);
}

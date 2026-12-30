package com.raikiservices.licensemanager.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByCode(String code);
    boolean existsByCode(String code);
    List<Product> findByActiveTrue();

    @Query("""
        SELECT DISTINCT p FROM Product p
        LEFT JOIN Plan pl ON pl.product = p AND pl.active = true
        WHERE p.active = true
          AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.code) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.shortDescription) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:cycle IS NULL OR pl.billingCycle = :cycle)
          AND (:hasDownload = false OR (p.downloadUrl IS NOT NULL AND p.downloadUrl <> ''))
        ORDER BY p.createdAt DESC
    """)
    Page<Product> searchPublicProducts(
            @Param("search") String search,
            @Param("cycle") BillingCycle cycle,
            @Param("hasDownload") boolean hasDownload,
            Pageable pageable
    );

    @Query("""
        SELECT p FROM Product p
        WHERE (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.code) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:active IS NULL OR p.active = :active)
        ORDER BY p.createdAt DESC
    """)
    Page<Product> searchAdminProducts(
            @Param("search") String search,
            @Param("active") Boolean active,
            Pageable pageable
    );
}

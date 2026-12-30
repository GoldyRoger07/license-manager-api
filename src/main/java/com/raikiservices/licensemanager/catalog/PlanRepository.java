package com.raikiservices.licensemanager.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface PlanRepository extends JpaRepository<Plan, Long> {
    List<Plan> findByProductIdAndActiveTrue(Long productId);
    List<Plan> findByProductId(Long productId);
}

package com.raikiservices.licensemanager.subscription;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductTrialRepository extends JpaRepository<ProductTrialUsed, Long> {
    boolean existsByProductIdAndUserId(Long productId, Long userId);
    boolean existsByProductIdAndMachineFingerprint(Long productId, String machineFingerprint);
}

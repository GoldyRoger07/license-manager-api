package com.raikiservices.licensemanager.subscription;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Subscription> findByLicenseKey(String licenseKey);
    List<Subscription> findAllByOrderByCreatedAtDesc();
}

package com.raikiservices.licensemanager.activation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface ActivationRepository extends JpaRepository<Activation, Long> {
    Optional<Activation> findBySubscriptionIdAndMachineFingerprint(Long subscriptionId, String machineFingerprint);
    long countBySubscriptionId(Long subscriptionId);
    List<Activation> findBySubscriptionId(Long subscriptionId);
}

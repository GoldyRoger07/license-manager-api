package com.raikiservices.licensemanager.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface PaymentRepository extends JpaRepository<PaymentProof, Long> {
    List<PaymentProof> findByStatusOrderByCreatedAtAsc(PaymentStatus status);
    List<PaymentProof> findBySubmittedByUserIdOrderByCreatedAtDesc(Long userId);
}

package com.raikiservices.licensemanager.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

interface EmailOtpRepository extends JpaRepository<EmailOtp, Long> {
    Optional<EmailOtp> findTopByEmailAndUsedFalseOrderByIdDesc(String email);
}

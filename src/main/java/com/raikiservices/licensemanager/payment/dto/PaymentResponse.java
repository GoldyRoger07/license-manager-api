package com.raikiservices.licensemanager.payment.dto;

import com.raikiservices.licensemanager.payment.PaymentMethod;
import com.raikiservices.licensemanager.payment.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long id,
        Long subscriptionId,
        String licenseKey,
        String productName,
        String planName,
        String customerEmail,
        String companyName,
        BigDecimal amount,
        String currency,
        PaymentMethod paymentMethod,
        String transactionReference,
        boolean hasReceiptFile,
        PaymentStatus status,
        String adminNotes,
        Instant reviewedAt,
        Instant createdAt
) {}

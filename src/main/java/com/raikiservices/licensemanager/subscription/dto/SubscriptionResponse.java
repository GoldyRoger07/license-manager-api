package com.raikiservices.licensemanager.subscription.dto;

import com.raikiservices.licensemanager.catalog.BillingCycle;
import com.raikiservices.licensemanager.subscription.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record SubscriptionResponse(
        Long id,
        String customerEmail,
        String companyName,
        String productCode,
        String productName,
        String planName,
        BillingCycle billingCycle,
        BigDecimal price,
        String currency,
        int maxDevices,
        String licenseKey,
        SubscriptionStatus status,
        Instant currentPeriodStart,
        Instant currentPeriodEnd,
        Instant createdAt
) {}

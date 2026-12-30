package com.raikiservices.licensemanager.catalog.dto;

import com.raikiservices.licensemanager.catalog.BillingCycle;

import java.math.BigDecimal;

public record PlanResponse(
        Long id,
        Long productId,
        String productName,
        String name,
        BillingCycle billingCycle,
        BigDecimal price,
        String currency,
        int maxDevices,
        int gracePeriodDays,
        String featuresJson,
        boolean active,
        int trialDays
) {}

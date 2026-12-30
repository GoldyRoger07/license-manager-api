package com.raikiservices.licensemanager.catalog.dto;

import java.time.Instant;
import java.util.List;

public record ProductAdminResponse(
        Long id,
        String code,
        String name,
        String shortDescription,
        String longDescriptionHtml,
        String downloadUrl,
        String publicKeyPem,
        boolean active,
        Instant createdAt,
        List<PlanResponse> plans
) {}

package com.raikiservices.licensemanager.catalog.dto;

import java.util.List;

public record ProductPublicResponse(
        Long id,
        String code,
        String name,
        String shortDescription,
        String longDescriptionHtml,
        String downloadUrl,
        List<PlanResponse> plans
) {}

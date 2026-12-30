package com.raikiservices.licensemanager.catalog.dto;

import java.util.List;

public record ProductPublicResponse(
        Long id,
        String code,
        String name,
        List<PlanResponse> plans
) {}

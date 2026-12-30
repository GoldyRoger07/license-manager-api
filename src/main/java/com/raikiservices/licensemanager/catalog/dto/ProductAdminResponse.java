package com.raikiservices.licensemanager.catalog.dto;

import java.time.Instant;
import java.util.List;

public record ProductAdminResponse(
        Long id,
        String code,
        String name,
        String publicKeyPem, // À copier dans le code source de votre logiciel Windows
        boolean active,
        Instant createdAt,
        List<PlanResponse> plans
) {}

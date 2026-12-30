package com.raikiservices.licensemanager.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProductDetailsRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 300) String shortDescription,
        String longDescriptionHtml,
        @Size(max = 500) String downloadUrl
) {}

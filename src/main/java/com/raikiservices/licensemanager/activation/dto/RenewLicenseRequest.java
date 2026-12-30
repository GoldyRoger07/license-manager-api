package com.raikiservices.licensemanager.activation.dto;

import jakarta.validation.constraints.NotBlank;

public record RenewLicenseRequest(
        @NotBlank(message = "Le code produit est obligatoire")
        String productCode,

        @NotBlank(message = "La clé de licence est obligatoire")
        String licenseKey,

        @NotBlank(message = "L'empreinte matérielle est obligatoire")
        String machineFingerprint
) {}

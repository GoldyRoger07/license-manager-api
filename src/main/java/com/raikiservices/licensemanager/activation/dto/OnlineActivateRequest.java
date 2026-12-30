package com.raikiservices.licensemanager.activation.dto;

import jakarta.validation.constraints.NotBlank;

public record OnlineActivateRequest(
        @NotBlank(message = "Le code produit est obligatoire")
        String productCode,

        @NotBlank(message = "La clé de licence est obligatoire")
        String licenseKey,

        @NotBlank(message = "L'empreinte matérielle de la machine est obligatoire")
        String machineFingerprint,

        String deviceName // Optionnel : nom du PC Windows (ex: "PC-COMPTA-01")
) {}

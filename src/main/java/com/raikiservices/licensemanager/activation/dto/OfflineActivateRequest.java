package com.raikiservices.licensemanager.activation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OfflineActivateRequest(
        @NotNull(message = "L'identifiant de l'abonnement est obligatoire")
        Long subscriptionId,

        @NotBlank(message = "L'empreinte matérielle du PC est obligatoire")
        String machineFingerprint,

        String deviceName
) {}

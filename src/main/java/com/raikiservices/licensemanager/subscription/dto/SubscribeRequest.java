package com.raikiservices.licensemanager.subscription.dto;

import jakarta.validation.constraints.NotNull;

public record SubscribeRequest(
        @NotNull(message = "L'identifiant du plan est obligatoire")
        Long planId
) {}

package com.raikiservices.licensemanager.catalog.dto;

import com.raikiservices.licensemanager.catalog.BillingCycle;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreatePlanRequest(
        @NotBlank(message = "Le nom du plan est obligatoire")
        @Size(max = 100)
        String name,

        @NotNull(message = "Le cycle de facturation (MONTHLY ou YEARLY) est obligatoire")
        BillingCycle billingCycle,

        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.00", message = "Le prix doit être positif")
        BigDecimal price,

        @NotBlank
        @Size(max = 10)
        String currency, // ex: "USD" ou "HTG"

        @Min(value = 1, message = "Au moins 1 poste autorisé")
        int maxDevices,

        @Min(value = 0)
        int gracePeriodDays,

        @Min(value = 0)
        int trialDays,

        String featuresJson // Optionnel ex: "{\"multiUser\": true}"
) {}

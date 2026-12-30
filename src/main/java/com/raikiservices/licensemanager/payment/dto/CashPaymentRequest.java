package com.raikiservices.licensemanager.payment.dto;

import jakarta.validation.constraints.NotNull;

public record CashPaymentRequest(
        @NotNull(message = "L'identifiant de l'abonnement est requis")
        Long subscriptionId,
        String notes
) {}

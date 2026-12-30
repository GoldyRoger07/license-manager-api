package com.raikiservices.licensemanager.activation.dto;

import java.time.Instant;

public record LicenseTokenResponse(
        String licenseToken,      // Le contenu exact du fichier .lic signé en RS256
        Instant validUntil,       // Date d'expiration incluant les jours de grâce
        Instant subscriptionEnd,  // Date réelle de fin d'abonnement payé
        int activeDevices,
        int maxDevices
) {}

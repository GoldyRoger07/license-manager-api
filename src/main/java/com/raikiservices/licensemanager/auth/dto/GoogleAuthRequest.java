package com.raikiservices.licensemanager.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record GoogleAuthRequest(
        @NotBlank(message = "Le jeton Google est requis")
        String idToken,
        String companyName // Optionnel : si l'entreprise le renseigne dès la 1ère connexion
) {}

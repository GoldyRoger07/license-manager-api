package com.raikiservices.licensemanager.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
        @NotBlank(message = "Le code produit est obligatoire")
        @Pattern(regexp = "^[A-Z0-9_]{3,50}$", message = "Utilisez uniquement des majuscules, chiffres et underscores (ex: SECOGROUPE_MGR)")
        String code,

        @NotBlank(message = "Le nom du logiciel est obligatoire")
        @Size(max = 150)
        String name
) {}

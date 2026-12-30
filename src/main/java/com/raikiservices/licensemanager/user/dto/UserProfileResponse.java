package com.raikiservices.licensemanager.user.dto;

import com.raikiservices.licensemanager.user.Role;
import java.time.Instant;

public record UserProfileResponse(
        Long id,
        String email,
        String companyName,
        Role role,
        boolean hasGoogleLinked,
        Instant createdAt
) {}

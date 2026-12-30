package com.raikiservices.licensemanager.auth.dto;

import com.raikiservices.licensemanager.user.dto.UserProfileResponse;

public record AuthResponse(
        String accessToken,
        UserProfileResponse user
) {}

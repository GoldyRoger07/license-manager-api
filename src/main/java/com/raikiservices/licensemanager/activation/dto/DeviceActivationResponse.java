package com.raikiservices.licensemanager.activation.dto;

import java.time.Instant;

public record DeviceActivationResponse(
        Long id,
        String machineFingerprint,
        String deviceName,
        Instant lastLeaseExpiresAt,
        Instant lastSyncAt
) {}

package com.raikiservices.licensemanager.activation;

import com.raikiservices.licensemanager.activation.dto.DeviceActivationResponse;
import com.raikiservices.licensemanager.activation.dto.LicenseTokenResponse;
import com.raikiservices.licensemanager.activation.dto.OfflineActivateRequest;
import com.raikiservices.licensemanager.common.security.JwtAuthenticationFilter.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/customer/devices")
@RequiredArgsConstructor
public class CustomerDeviceController {

    private final LicenseActivationService activationService;

    /**
     * Télécharge directement le fichier physique "license.lic" pour un PC hors ligne.
     */
    @PostMapping("/offline-download")
    public ResponseEntity<byte[]> downloadOfflineLicenseFile(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody OfflineActivateRequest request
    ) {
        LicenseTokenResponse response = activationService.activateOfflineForCustomer(currentUser.id(), request);
        byte[] fileContent = response.licenseToken().getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"license.lic\"")
                .body(fileContent);
    }

    @GetMapping("/subscription/{subscriptionId}")
    public List<DeviceActivationResponse> listDevicesForSubscription(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @PathVariable Long subscriptionId
    ) {
        return activationService.getSubscriptionDevices(currentUser.id(), subscriptionId);
    }

    @DeleteMapping("/{activationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeDevice(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @PathVariable Long activationId
    ) {
        activationService.revokeDevice(currentUser.id(), activationId);
    }
}

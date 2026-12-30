package com.raikiservices.licensemanager.activation;

import com.raikiservices.licensemanager.activation.dto.LicenseTokenResponse;
import com.raikiservices.licensemanager.activation.dto.OnlineActivateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/licenses")
@RequiredArgsConstructor
public class PublicLicenseController {

    private final LicenseActivationService activationService;

    @PostMapping({"/activate", "/renew"})
    public LicenseTokenResponse activateOrRenew(@Valid @RequestBody OnlineActivateRequest request) {
        return activationService.activateOrRenewOnline(request);
    }
}

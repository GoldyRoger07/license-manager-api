package com.raikiservices.licensemanager.subscription;

import com.raikiservices.licensemanager.subscription.dto.SubscriptionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/subscriptions")
@RequiredArgsConstructor
public class AdminSubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping
    public List<SubscriptionResponse> listAll() {
        return subscriptionService.getAllSubscriptions();
    }

    @PatchMapping("/{id}/status")
    public SubscriptionResponse changeStatus(@PathVariable Long id, @RequestParam SubscriptionStatus status) {
        return subscriptionService.updateStatus(id, status);
    }
}

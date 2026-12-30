package com.raikiservices.licensemanager.subscription;

import com.raikiservices.licensemanager.common.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.raikiservices.licensemanager.subscription.dto.SubscribeRequest;
import com.raikiservices.licensemanager.subscription.dto.SubscriptionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/subscriptions")
@RequiredArgsConstructor
public class CustomerSubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse subscribe(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody SubscribeRequest request
    ) {
        return subscriptionService.createSubscription(currentUser.id(), request.planId());
    }

    @GetMapping
    public List<SubscriptionResponse> mySubscriptions(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return subscriptionService.getCustomerSubscriptions(currentUser.id());
    }
}

package com.raikiservices.licensemanager.payment;

import com.raikiservices.licensemanager.common.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.raikiservices.licensemanager.payment.dto.PaymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/customer/payments")
@RequiredArgsConstructor
public class CustomerPaymentController {

    private final PaymentService paymentService;

    @PostMapping(value = "/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse submitPaymentProof(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @RequestParam Long subscriptionId,
            @RequestParam PaymentMethod paymentMethod,
            @RequestParam(required = false) String transactionReference,
            @RequestParam(required = false) MultipartFile receipt
    ) {
        return paymentService.submitProof(
                currentUser.id(),
                subscriptionId,
                paymentMethod,
                transactionReference,
                receipt
        );
    }

    @GetMapping
    public List<PaymentResponse> myPayments(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return paymentService.getCustomerPayments(currentUser.id());
    }
}

package com.raikiservices.licensemanager.payment;

import com.raikiservices.licensemanager.common.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.raikiservices.licensemanager.payment.dto.CashPaymentRequest;
import com.raikiservices.licensemanager.payment.dto.PaymentResponse;
import com.raikiservices.licensemanager.payment.dto.ReviewPaymentRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/admin/payments")
@RequiredArgsConstructor
public class AdminPaymentController {

    private final PaymentService paymentService;

    @GetMapping("/pending")
    public List<PaymentResponse> listPendingPayments() {
        return paymentService.getPendingPayments();
    }

    @PostMapping("/{paymentId}/review")
    public PaymentResponse reviewPayment(
            @AuthenticationPrincipal AuthenticatedUser admin,
            @PathVariable Long paymentId,
            @Valid @RequestBody ReviewPaymentRequest request
    ) {
        return paymentService.reviewPayment(paymentId, admin.id(), request);
    }

    @PostMapping("/cash")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse recordCashPayment(
            @AuthenticationPrincipal AuthenticatedUser admin,
            @Valid @RequestBody CashPaymentRequest request
    ) {
        return paymentService.recordCashPayment(admin.id(), request);
    }

    @GetMapping("/{paymentId}/receipt")
    public ResponseEntity<Resource> viewReceipt(@PathVariable Long paymentId) throws Exception {
        Resource resource = paymentService.loadReceiptFile(paymentId);
        String contentType = Files.probeContentType(Paths.get(resource.getURI()));
        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}

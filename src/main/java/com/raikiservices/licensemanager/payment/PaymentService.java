package com.raikiservices.licensemanager.payment;

import com.raikiservices.licensemanager.catalog.BillingCycle;
import com.raikiservices.licensemanager.common.exception.BusinessException;
import com.raikiservices.licensemanager.common.storage.ReceiptStorageService;
import com.raikiservices.licensemanager.payment.dto.CashPaymentRequest;
import com.raikiservices.licensemanager.payment.dto.PaymentResponse;
import com.raikiservices.licensemanager.payment.dto.ReviewPaymentRequest;
import com.raikiservices.licensemanager.subscription.Subscription;
import com.raikiservices.licensemanager.subscription.SubscriptionService;
import com.raikiservices.licensemanager.subscription.SubscriptionStatus;
import com.raikiservices.licensemanager.user.User;
import com.raikiservices.licensemanager.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final SubscriptionService subscriptionService;
    private final UserService userService;
    private final ReceiptStorageService storageService;

    @Transactional
    public PaymentResponse submitProof(
            Long userId,
            Long subscriptionId,
            PaymentMethod method,
            String transactionReference,
            MultipartFile receiptFile
    ) {
        User user = userService.getById(userId);
        Subscription sub = subscriptionService.getById(subscriptionId);

        if (!sub.getUser().getId().equals(userId)) {
            throw new BusinessException("Cet abonnement ne vous appartient pas.", HttpStatus.FORBIDDEN);
        }

        String storedFilename = (receiptFile != null && !receiptFile.isEmpty())
                ? storageService.store(receiptFile)
                : null;

        if (storedFilename == null && (transactionReference == null || transactionReference.isBlank())) {
            throw new BusinessException("Fournissez soit une photo/PDF du reçu, soit un numéro de transaction.");
        }

        PaymentProof proof = PaymentProof.builder()
                .subscription(sub)
                .submittedByUser(user)
                .amount(sub.getPlan().getPrice())
                .currency(sub.getPlan().getCurrency())
                .paymentMethod(method)
                .transactionReference(transactionReference)
                .receiptFilePath(storedFilename)
                .status(PaymentStatus.PENDING)
                .build();

        return toResponse(paymentRepository.save(proof));
    }

    @Transactional
    public PaymentResponse reviewPayment(Long paymentId, Long adminId, ReviewPaymentRequest request) {
        PaymentProof proof = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException("Preuve de paiement introuvable", HttpStatus.NOT_FOUND));

        if (proof.getStatus() != PaymentStatus.PENDING) {
            throw new BusinessException("Ce paiement a déjà été traité.");
        }

        proof.setReviewedByAdminId(adminId);
        proof.setReviewedAt(Instant.now());
        proof.setAdminNotes(request.adminNotes());

        if (request.approved()) {
            proof.setStatus(PaymentStatus.APPROVED);
            extendSubscription(proof.getSubscription());
        } else {
            proof.setStatus(PaymentStatus.REJECTED);
        }

        return toResponse(paymentRepository.save(proof));
    }

    @Transactional
    public PaymentResponse recordCashPayment(Long adminId, CashPaymentRequest request) {
        Subscription sub = subscriptionService.getById(request.subscriptionId());

        PaymentProof proof = PaymentProof.builder()
                .subscription(sub)
                .submittedByUser(sub.getUser())
                .amount(sub.getPlan().getPrice())
                .currency(sub.getPlan().getCurrency())
                .paymentMethod(PaymentMethod.CASH)
                .transactionReference("CASH-" + System.currentTimeMillis())
                .status(PaymentStatus.APPROVED)
                .reviewedByAdminId(adminId)
                .reviewedAt(Instant.now())
                .adminNotes(request.notes())
                .build();

        extendSubscription(sub);
        return toResponse(paymentRepository.save(proof));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPendingPayments() {
        return paymentRepository.findByStatusOrderByCreatedAtAsc(PaymentStatus.PENDING).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getCustomerPayments(Long userId) {
        return paymentRepository.findBySubmittedByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public Resource loadReceiptFile(Long paymentId) {
        PaymentProof proof = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException("Paiement introuvable", HttpStatus.NOT_FOUND));
        if (proof.getReceiptFilePath() == null) {
            throw new BusinessException("Aucun fichier joint à ce paiement.", HttpStatus.NOT_FOUND);
        }
        return storageService.loadAsResource(proof.getReceiptFilePath());
    }

    private void extendSubscription(Subscription sub) {
        Instant now = Instant.now();
        Instant baseInstant = (sub.getCurrentPeriodEnd() != null && sub.getCurrentPeriodEnd().isAfter(now))
                ? sub.getCurrentPeriodEnd()
                : now;

        LocalDateTime baseDateTime = LocalDateTime.ofInstant(baseInstant, ZoneOffset.UTC);
        LocalDateTime newEndDateTime = (sub.getPlan().getBillingCycle() == BillingCycle.YEARLY)
                ? baseDateTime.plusYears(1)
                : baseDateTime.plusMonths(1);

        if (sub.getCurrentPeriodStart() == null) {
            sub.setCurrentPeriodStart(now);
        }
        sub.setCurrentPeriodEnd(newEndDateTime.toInstant(ZoneOffset.UTC));
        sub.setStatus(SubscriptionStatus.ACTIVE);
        subscriptionService.save(sub);
    }

    private PaymentResponse toResponse(PaymentProof p) {
        Subscription sub = p.getSubscription();
        return new PaymentResponse(
                p.getId(),
                sub.getId(),
                sub.getLicenseKey(),
                sub.getPlan().getProduct().getName(),
                sub.getPlan().getName(),
                p.getSubmittedByUser().getEmail(),
                p.getSubmittedByUser().getCompanyName(),
                p.getAmount(),
                p.getCurrency(),
                p.getPaymentMethod(),
                p.getTransactionReference(),
                p.getReceiptFilePath() != null,
                p.getStatus(),
                p.getAdminNotes(),
                p.getReviewedAt(),
                p.getCreatedAt()
        );
    }
}

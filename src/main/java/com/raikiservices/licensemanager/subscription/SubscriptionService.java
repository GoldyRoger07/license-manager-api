package com.raikiservices.licensemanager.subscription;

import com.raikiservices.licensemanager.catalog.CatalogService;
import com.raikiservices.licensemanager.catalog.Plan;
import com.raikiservices.licensemanager.common.exception.BusinessException;
import com.raikiservices.licensemanager.subscription.dto.SubscriptionResponse;
import com.raikiservices.licensemanager.user.User;
import com.raikiservices.licensemanager.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private static final String KEY_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final SubscriptionRepository subscriptionRepository;
    private final UserService userService;
    private final CatalogService catalogService;
    private final ProductTrialRepository trialRepository;

    @Transactional
    public SubscriptionResponse createSubscription(Long userId, Long planId) {
        User user = userService.getById(userId);
        Plan plan = catalogService.getPlanById(planId);

        Long productId = plan.getProduct().getId();
        boolean eligibleForTrial = plan.getTrialDays() > 0
                && !trialRepository.existsByProductIdAndUserId(productId, userId);

        if (!plan.isActive() || !plan.getProduct().isActive()) {
            throw new BusinessException("Ce plan d'abonnement n'est plus disponible.");
        }

        Instant now = Instant.now();

        Subscription sub = Subscription.builder()
                .user(user)
                .plan(plan)
                .licenseKey(generateReadableLicenseKey())
                .isTrial(eligibleForTrial)
                .status(eligibleForTrial ? SubscriptionStatus.TRIALING : SubscriptionStatus.PENDING_PAYMENT)
                .currentPeriodStart(eligibleForTrial ? now : null)
                .currentPeriodEnd(eligibleForTrial ? now.plus(plan.getTrialDays(), ChronoUnit.DAYS) : null)
                .build();

                if (eligibleForTrial) {
                    trialRepository.save(ProductTrialUsed.builder()
                            .productId(productId)
                            .userId(userId)
                            .build());
                }

        return toResponse(subscriptionRepository.save(sub));
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getCustomerSubscriptions(Long userId) {
        return subscriptionRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getAllSubscriptions() {
        return subscriptionRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SubscriptionResponse updateStatus(Long subscriptionId, SubscriptionStatus status) {
        Subscription sub = getById(subscriptionId);
        sub.setStatus(status);
        return toResponse(subscriptionRepository.save(sub));
    }

    // Méthodes exposées aux features payment et activation
    public Subscription getById(Long id) {
        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Abonnement introuvable", HttpStatus.NOT_FOUND));
    }

    public Subscription getByLicenseKey(String licenseKey) {
        return subscriptionRepository.findByLicenseKey(licenseKey.toUpperCase().trim())
                .orElseThrow(() -> new BusinessException("Clé de licence invalide", HttpStatus.NOT_FOUND));
    }

    @Transactional
    public Subscription save(Subscription sub) {
        return subscriptionRepository.save(sub);
    }

    public SubscriptionResponse toResponse(Subscription s) {
        Plan p = s.getPlan();
        return new SubscriptionResponse(
                s.getId(),
                s.getUser().getEmail(),
                s.getUser().getCompanyName(),
                p.getProduct().getCode(),
                p.getProduct().getName(),
                p.getName(),
                p.getBillingCycle(),
                p.getPrice(),
                p.getCurrency(),
                p.getMaxDevices(),
                s.getLicenseKey(),
                s.getStatus(),
                s.getCurrentPeriodStart(),
                s.getCurrentPeriodEnd(),
                s.getCreatedAt()
        );
    }

    private String generateReadableLicenseKey() {
        StringBuilder sb = new StringBuilder(19);
        for (int group = 0; group < 4; group++) {
            if (group > 0) sb.append('-');
            for (int i = 0; i < 4; i++) {
                sb.append(KEY_CHARS.charAt(RANDOM.nextInt(KEY_CHARS.length())));
            }
        }
        return sb.toString(); // Exemple : "K9P4-M2X8-R7W3-T5N2"
    }
}

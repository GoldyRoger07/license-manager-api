package com.raikiservices.licensemanager.activation;

import com.raikiservices.licensemanager.activation.dto.*;
import com.raikiservices.licensemanager.catalog.Plan;
import com.raikiservices.licensemanager.catalog.Product;
import com.raikiservices.licensemanager.common.crypto.LicenseCryptoService;
import com.raikiservices.licensemanager.common.exception.BusinessException;
import com.raikiservices.licensemanager.subscription.ProductTrialRepository;
import com.raikiservices.licensemanager.subscription.ProductTrialUsed;
import com.raikiservices.licensemanager.subscription.Subscription;
import com.raikiservices.licensemanager.subscription.SubscriptionService;
import com.raikiservices.licensemanager.subscription.SubscriptionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LicenseActivationService {

    private final ActivationRepository activationRepository;
    private final SubscriptionService subscriptionService;
    private final LicenseCryptoService cryptoService;
    private final ProductTrialRepository trialRepository;
    /**
     * Appelé directement par le logiciel Windows (en ligne) pour activer ou renouveler son jeton.
     */
    @Transactional
    public LicenseTokenResponse activateOrRenewOnline(OnlineActivateRequest request) {
        Subscription sub = subscriptionService.getByLicenseKey(request.licenseKey());
        Product product = sub.getPlan().getProduct();

        if (!product.getCode().equalsIgnoreCase(request.productCode().trim())) {
            throw new BusinessException("Cette clé de licence ne correspond pas à ce logiciel.", HttpStatus.FORBIDDEN);
        }

        return issueLicenseToken(sub, request.machineFingerprint(), request.deviceName());
    }

    /**
     * Appelé depuis le portail web par un client pour activer un PC 100% hors ligne.
     */
    @Transactional
    public LicenseTokenResponse activateOfflineForCustomer(Long userId, OfflineActivateRequest request) {
        Subscription sub = subscriptionService.getById(request.subscriptionId());

        if (!sub.getUser().getId().equals(userId)) {
            throw new BusinessException("Cet abonnement ne vous appartient pas.", HttpStatus.FORBIDDEN);
        }

        return issueLicenseToken(sub, request.machineFingerprint(), request.deviceName());
    }

    @Transactional(readOnly = true)
    public List<DeviceActivationResponse> getSubscriptionDevices(Long userId, Long subscriptionId) {
        Subscription sub = subscriptionService.getById(subscriptionId);
        if (!sub.getUser().getId().equals(userId)) {
            throw new BusinessException("Accès refusé à cet abonnement.", HttpStatus.FORBIDDEN);
        }

        return activationRepository.findBySubscriptionId(subscriptionId).stream()
                .map(this::toDeviceResponse)
                .toList();
    }

    /**
     * Permet au client de libérer un PC (ex: ordinateur en panne ou remplacé).
     */
    @Transactional
    public void revokeDevice(Long userId, Long activationId) {
        Activation activation = activationRepository.findById(activationId)
                .orElseThrow(() -> new BusinessException("Poste introuvable", HttpStatus.NOT_FOUND));

        if (!activation.getSubscription().getUser().getId().equals(userId)) {
            throw new BusinessException("Vous n'êtes pas autorisé à révoquer ce poste.", HttpStatus.FORBIDDEN);
        }

        activationRepository.delete(activation);
    }

    private LicenseTokenResponse issueLicenseToken(Subscription sub, String rawFingerprint, String deviceName) {
        validateSubscriptionEligibility(sub);

        String fingerprint = rawFingerprint.trim();
        Plan plan = sub.getPlan();
        Product product = plan.getProduct();

        if (sub.isTrial()) {
            if (trialRepository.existsByProductIdAndMachineFingerprint(product.getId(), fingerprint)) {
                throw new BusinessException("Cet ordinateur a déjà bénéficié d'une période d'essai gratuite pour ce logiciel.", HttpStatus.CONFLICT);
            }
            trialRepository.save(ProductTrialUsed.builder()
                    .productId(product.getId())
                    .machineFingerprint(fingerprint)
                    .build());
        }
        // Vérification ou enregistrement de la machine Windows
        Activation activation = activationRepository
                .findBySubscriptionIdAndMachineFingerprint(sub.getId(), fingerprint)
                .orElseGet(() -> {
                    long currentCount = activationRepository.countBySubscriptionId(sub.getId());
                    if (currentCount >= plan.getMaxDevices()) {
                        throw new BusinessException(
                                "Nombre maximum de postes atteint (" + plan.getMaxDevices() + "). " +
                                "Libérez un ancien poste depuis votre espace client.",
                                HttpStatus.CONFLICT
                        );
                    }
                    return Activation.builder()
                            .subscription(sub)
                            .machineFingerprint(fingerprint)
                            .build();
                });

        // Pas de jours de grâce supplémentaires durant un essai gratuit
        int extraGraceDays = sub.isTrial() ? 0 : plan.getGracePeriodDays();
        Instant leaseValidUntil = sub.getCurrentPeriodEnd().plus(extraGraceDays, ChronoUnit.DAYS);

        if (deviceName != null && !deviceName.isBlank()) {
            activation.setDeviceName(deviceName.trim());
        }
        activation.setLastLeaseExpiresAt(leaseValidUntil);
        activation.setLastSyncAt(Instant.now());
        activationRepository.save(activation);

        // Signature cryptographique du jeton .lic avec la clé privée du logiciel
        String signedToken = cryptoService.signOfflineLicense(
                product.getEncryptedPrivateKey(),
                product.getCode(),
                sub.getLicenseKey(),
                fingerprint,
                sub.getUser().getCompanyName(),
                leaseValidUntil,
                plan.getFeaturesJson()
        );

        int activeCount = (int) activationRepository.countBySubscriptionId(sub.getId());

        return new LicenseTokenResponse(
                signedToken,
                leaseValidUntil,
                sub.getCurrentPeriodEnd(),
                activeCount,
                plan.getMaxDevices()
        );
    }

    private void validateSubscriptionEligibility(Subscription sub) {
        if (sub.getStatus() != SubscriptionStatus.ACTIVE && sub.getStatus() != SubscriptionStatus.TRIALING) {
            throw new BusinessException("Abonnement inactif ou en attente de paiement.", HttpStatus.PAYMENT_REQUIRED);
        }
        if (sub.getStatus() == SubscriptionStatus.CANCELED || sub.getStatus() == SubscriptionStatus.EXPIRED) {
            throw new BusinessException("Abonnement suspendu ou expiré.", HttpStatus.FORBIDDEN);
        }
        if (sub.getCurrentPeriodEnd() == null || sub.getCurrentPeriodEnd().isBefore(Instant.now())) {
            throw new BusinessException("Votre période d'abonnement est arrivée à expiration. Veuillez renouveler.", HttpStatus.PAYMENT_REQUIRED);
        }
    }

    private DeviceActivationResponse toDeviceResponse(Activation a) {
        return new DeviceActivationResponse(
                a.getId(),
                a.getMachineFingerprint(),
                a.getDeviceName(),
                a.getLastLeaseExpiresAt(),
                a.getLastSyncAt()
        );
    }
}

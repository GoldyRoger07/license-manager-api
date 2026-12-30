package com.raikiservices.licensemanager.analytics;

import com.raikiservices.licensemanager.analytics.DashboardStatsResponse.ProductRevenueStat;
import com.raikiservices.licensemanager.catalog.BillingCycle;
import com.raikiservices.licensemanager.payment.PaymentProof;
import com.raikiservices.licensemanager.payment.PaymentStatus;
import com.raikiservices.licensemanager.subscription.Subscription;
import com.raikiservices.licensemanager.subscription.SubscriptionStatus;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final EntityManager em;

    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats() {
        List<Subscription> activeSubs = em.createQuery(
                "SELECT s FROM Subscription s JOIN FETCH s.plan p JOIN FETCH p.product WHERE s.status = :status",
                Subscription.class
        ).setParameter("status", SubscriptionStatus.ACTIVE).getResultList();

        Instant startOfMonth = LocalDate.now(ZoneOffset.UTC).withDayOfMonth(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        List<PaymentProof> approvedPayments = em.createQuery(
                "SELECT p FROM PaymentProof p JOIN FETCH p.subscription s JOIN FETCH s.plan pl JOIN FETCH pl.product WHERE p.status = :status",
                PaymentProof.class
        ).setParameter("status", PaymentStatus.APPROVED).getResultList();

        Long pendingCount = em.createQuery(
                "SELECT COUNT(p) FROM PaymentProof p WHERE p.status = :status", Long.class
        ).setParameter("status", PaymentStatus.PENDING).getSingleResult();

        // 1. Calcul du MRR (Mensuel + Annuel/12) par devise (HTG / USD)
        Map<String, BigDecimal> mrrByCurrency = new HashMap<>();
        Instant inSevenDays = Instant.now().plus(7, ChronoUnit.DAYS);
        long expiringSoon = 0;

        for (Subscription sub : activeSubs) {
            String currency = sub.getPlan().getCurrency();
            BigDecimal price = sub.getPlan().getPrice();
            BigDecimal monthlyEquivalent = (sub.getPlan().getBillingCycle() == BillingCycle.YEARLY)
                    ? price.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP)
                    : price;

            mrrByCurrency.merge(currency, monthlyEquivalent, BigDecimal::add);

            if (sub.getCurrentPeriodEnd() != null && sub.getCurrentPeriodEnd().isBefore(inSevenDays)) {
                expiringSoon++;
            }
        }

        // 2. Revenus du mois en cours & Revenus totaux par logiciel
        Map<String, BigDecimal> currentMonthRevenue = new HashMap<>();
        Map<String, Map<String, BigDecimal>> prodRevMap = new HashMap<>();
        Map<String, Long> prodActiveCount = new HashMap<>();

        for (Subscription sub : activeSubs) {
            prodActiveCount.merge(sub.getPlan().getProduct().getName(), 1L, Long::sum);
        }

        for (PaymentProof pay : approvedPayments) {
            if (pay.getReviewedAt() != null && !pay.getReviewedAt().isBefore(startOfMonth)) {
                currentMonthRevenue.merge(pay.getCurrency(), pay.getAmount(), BigDecimal::add);
            }
            String prodName = pay.getSubscription().getPlan().getProduct().getName();
            prodRevMap.computeIfAbsent(prodName, k -> new HashMap<>())
                      .merge(pay.getCurrency(), pay.getAmount(), BigDecimal::add);
        }

        List<ProductRevenueStat> productStats = prodActiveCount.keySet().stream()
                .map(name -> new ProductRevenueStat(
                        name,
                        prodActiveCount.getOrDefault(name, 0L),
                        prodRevMap.getOrDefault(name, Map.of())
                ))
                .toList();

        return new DashboardStatsResponse(
                mrrByCurrency,
                currentMonthRevenue,
                activeSubs.size(),
                pendingCount,
                expiringSoon,
                productStats
        );
    }
}

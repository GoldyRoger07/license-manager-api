package com.raikiservices.licensemanager.analytics;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardStatsResponse(
        Map<String, BigDecimal> mrrByCurrency,          // ex: {"HTG": 45000.00, "USD": 250.00}
        Map<String, BigDecimal> currentMonthRevenue,    // Encaissements approuvés ce mois-ci
        long activeSubscriptionsCount,
        long pendingPaymentsCount,
        long expiringSoonCount,                         // Expire dans moins de 7 jours
        List<ProductRevenueStat> revenueByProduct
) {
    public record ProductRevenueStat(
            String productName,
            long activeClients,
            Map<String, BigDecimal> totalRevenueByCurrency
    ) {}
}

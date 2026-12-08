package vn.restauranthub.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.features")
public record FeatureFlagsProperties(
        boolean reservations,
        boolean pickupSlotLimit,
        boolean vietqrPayment,
        boolean vouchers,
        boolean inventory,
        boolean reports,
        boolean realtime,
        boolean jwtRateLimit,
        boolean idempotency,
        boolean auditLog,
        boolean foodPairings,
        boolean eta,
        boolean offlineGps,
        boolean loyalty,
        boolean ingredientForecast,
        boolean excelExport,
        boolean chatboxContext
) {
}

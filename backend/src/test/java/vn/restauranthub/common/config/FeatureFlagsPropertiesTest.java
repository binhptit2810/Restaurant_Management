package vn.restauranthub.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import vn.restauranthub.support.AbstractIntegrationTest;

class FeatureFlagsPropertiesTest extends AbstractIntegrationTest {

    @Autowired
    private FeatureFlagsProperties featureFlags;

    @Test
    void bindsAllSeventeenFeatureFlagsWithSafeDefaults() {
        assertThat(featureFlags.jwtRateLimit()).isTrue();
        assertThat(featureFlags.reservations()).isFalse();
        assertThat(featureFlags.pickupSlotLimit()).isFalse();
        assertThat(featureFlags.vietqrPayment()).isFalse();
        assertThat(featureFlags.vouchers()).isFalse();
        assertThat(featureFlags.inventory()).isFalse();
        assertThat(featureFlags.reports()).isFalse();
        assertThat(featureFlags.realtime()).isFalse();
        assertThat(featureFlags.idempotency()).isFalse();
        assertThat(featureFlags.auditLog()).isFalse();
        assertThat(featureFlags.foodPairings()).isFalse();
        assertThat(featureFlags.eta()).isFalse();
        assertThat(featureFlags.offlineGps()).isFalse();
        assertThat(featureFlags.loyalty()).isFalse();
        assertThat(featureFlags.ingredientForecast()).isFalse();
        assertThat(featureFlags.excelExport()).isFalse();
        assertThat(featureFlags.chatboxContext()).isFalse();
    }
}

package vn.restauranthub.modules.payment.provider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import vn.restauranthub.modules.payment.provider.QrPaymentProvider.QrPaymentRequest;
import vn.restauranthub.modules.payment.provider.QrPaymentProvider.QrPaymentResult;

class MockVietQrPaymentProviderTest {

    private final MockVietQrPaymentProvider provider = new MockVietQrPaymentProvider(
            Clock.fixed(Instant.parse("2026-12-08T02:00:00Z"), ZoneOffset.UTC));

    @Test
    void generatesDeterministicVietQrPayloadForInvoiceAndAmount() {
        QrPaymentResult result = provider.generateQr(new QrPaymentRequest("INV-2026-001", 150000L, "Thanh toan ban T01"));

        assertThat(result.provider()).isEqualTo("MOCK_VIETQR");
        assertThat(result.amountVnd()).isEqualTo(150000L);
        assertThat(result.providerTxnRef()).startsWith("VQR-INV-2026-001-");
        assertThat(result.qrPayload())
                .contains("AMT=150000")
                .contains("REF=INV-2026-001")
                .contains("Thanh toan ban T01");
    }

    @Test
    void rejectsNonPositiveAmount() {
        assertThatThrownBy(() -> provider.generateQr(new QrPaymentRequest("INV-1", 0L, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

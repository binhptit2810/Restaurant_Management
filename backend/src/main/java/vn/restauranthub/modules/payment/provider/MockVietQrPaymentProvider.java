package vn.restauranthub.modules.payment.provider;

import java.time.Clock;
import org.springframework.stereotype.Component;

@Component
public class MockVietQrPaymentProvider implements QrPaymentProvider {

    private static final String PROVIDER_NAME = "MOCK_VIETQR";

    private final Clock clock;

    public MockVietQrPaymentProvider(Clock clock) {
        this.clock = clock;
    }

    @Override
    public String providerName() {
        return PROVIDER_NAME;
    }

    @Override
    public QrPaymentResult generateQr(QrPaymentRequest request) {
        if (request.amountVnd() <= 0) {
            throw new IllegalArgumentException("QR payment amount must be positive");
        }
        String sanitizedCode = request.invoiceCode().trim().toUpperCase();
        String txnRef = "VQR-" + sanitizedCode + "-" + clock.instant().toEpochMilli();
        String note = (request.description() == null || request.description().isBlank())
                ? "RESTAURANTHUB " + sanitizedCode
                : request.description().trim();
        // TODO(payment): Replace mock payload with real VietQR EMVCo / payment gateway integration, xem docs/module-checklist.md
        String payload = "VIETQR|BANK=970436|ACC=0123456789|AMT=" + request.amountVnd()
                + "|REF=" + sanitizedCode + "|INFO=" + note;
        return new QrPaymentResult(PROVIDER_NAME, txnRef, payload, request.amountVnd());
    }
}

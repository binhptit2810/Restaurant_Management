package vn.restauranthub.modules.payment.provider;

public interface QrPaymentProvider {

    String providerName();

    QrPaymentResult generateQr(QrPaymentRequest request);

    record QrPaymentRequest(String invoiceCode, long amountVnd, String description) {
    }

    record QrPaymentResult(String provider, String providerTxnRef, String qrPayload, long amountVnd) {
    }
}

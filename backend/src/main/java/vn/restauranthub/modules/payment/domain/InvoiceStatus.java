package vn.restauranthub.modules.payment.domain;

public enum InvoiceStatus {
    UNPAID,
    PARTIALLY_PAID,
    PAID,
    PENDING_REFUND,
    REFUNDED,
    VOIDED
}

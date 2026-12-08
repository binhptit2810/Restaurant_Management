package vn.restauranthub.modules.order.domain;

public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PREPARING,
    READY,
    PACKED,
    OUT_FOR_DELIVERY,
    COMPLETED,
    CANCELLED
}

package vn.restauranthub.modules.delivery.domain;

public enum DeliveryStatus {
    PENDING_ASSIGNMENT,
    ASSIGNED,
    PICKED_UP,
    IN_TRANSIT,
    DELIVERED,
    FAILED,
    CANCELLED
}

package vn.restauranthub.common.security;

public enum Role {
    ADMIN,
    RECEPTIONIST,
    CHEF,
    WAITER,
    CASHIER,
    DELIVERY_DRIVER,
    CUSTOMER;

    public String authority() {
        return "ROLE_" + name();
    }
}

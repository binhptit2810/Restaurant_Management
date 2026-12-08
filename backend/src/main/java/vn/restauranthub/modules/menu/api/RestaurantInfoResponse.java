package vn.restauranthub.modules.menu.api;

import java.math.BigDecimal;

public record RestaurantInfoResponse(
        Long id,
        String name,
        String description,
        String address,
        String phone,
        String email,
        BigDecimal latitude,
        BigDecimal longitude,
        String openingHours
) {
}

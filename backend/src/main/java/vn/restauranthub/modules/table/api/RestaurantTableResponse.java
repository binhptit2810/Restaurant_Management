package vn.restauranthub.modules.table.api;

public record RestaurantTableResponse(
        Long id,
        String code,
        String name,
        int capacity,
        String floorArea,
        String status,
        boolean active
) {
}

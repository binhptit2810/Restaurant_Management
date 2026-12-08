package vn.restauranthub.modules.menu.api;

public record MenuItemResponse(
        Long id,
        Long categoryId,
        String categoryName,
        String name,
        String slug,
        String description,
        long price,
        String imageUrl,
        boolean available,
        int spicyLevel,
        String tags
) {
}

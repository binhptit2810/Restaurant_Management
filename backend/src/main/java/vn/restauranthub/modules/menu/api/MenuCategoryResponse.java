package vn.restauranthub.modules.menu.api;

public record MenuCategoryResponse(
        Long id,
        String name,
        String slug,
        String description,
        int displayOrder
) {
}

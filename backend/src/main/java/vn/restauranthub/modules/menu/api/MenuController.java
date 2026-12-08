package vn.restauranthub.modules.menu.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.restauranthub.common.web.PageResponse;
import vn.restauranthub.modules.menu.service.MenuQueryService;

@RestController
@Tag(name = "Menu", description = "Public menu catalog and restaurant profile")
public class MenuController {

    private final MenuQueryService menuQueryService;

    public MenuController(MenuQueryService menuQueryService) {
        this.menuQueryService = menuQueryService;
    }

    @GetMapping("/api/menu-categories")
    @Operation(summary = "List active menu categories")
    public ResponseEntity<List<MenuCategoryResponse>> listCategories() {
        return ResponseEntity.ok(menuQueryService.listActiveCategories());
    }

    @GetMapping("/api/menu-items")
    @Operation(summary = "Search and filter menu items with pagination")
    public ResponseEntity<PageResponse<MenuItemResponse>> listMenuItems(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "id,asc") String sort) {
        return ResponseEntity.ok(menuQueryService.searchMenuItems(
                categoryId, minPrice, maxPrice, available, q, page, size, sort));
    }

    @GetMapping("/api/restaurant-info")
    @Operation(summary = "Get public restaurant contact, coordinates, and opening hours")
    public ResponseEntity<RestaurantInfoResponse> getRestaurantInfo() {
        return ResponseEntity.ok(menuQueryService.getRestaurantInfo());
    }
}

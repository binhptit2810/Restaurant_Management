package vn.restauranthub.modules.menu.service;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.restauranthub.common.error.BusinessException;
import vn.restauranthub.common.error.ErrorCode;
import vn.restauranthub.common.web.PageResponse;
import vn.restauranthub.modules.menu.api.MenuCategoryResponse;
import vn.restauranthub.modules.menu.api.MenuItemResponse;
import vn.restauranthub.modules.menu.api.RestaurantInfoResponse;
import vn.restauranthub.modules.menu.domain.MenuCategoryEntity;
import vn.restauranthub.modules.menu.domain.MenuItemEntity;
import vn.restauranthub.modules.menu.domain.RestaurantInfoEntity;
import vn.restauranthub.modules.menu.repository.MenuCategoryRepository;
import vn.restauranthub.modules.menu.repository.MenuItemRepository;
import vn.restauranthub.modules.menu.repository.RestaurantInfoRepository;

@Service
public class MenuQueryService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "price", "createdAt");

    private final MenuCategoryRepository menuCategoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantInfoRepository restaurantInfoRepository;

    public MenuQueryService(
            MenuCategoryRepository menuCategoryRepository,
            MenuItemRepository menuItemRepository,
            RestaurantInfoRepository restaurantInfoRepository) {
        this.menuCategoryRepository = menuCategoryRepository;
        this.menuItemRepository = menuItemRepository;
        this.restaurantInfoRepository = restaurantInfoRepository;
    }

    @Transactional(readOnly = true)
    public List<MenuCategoryResponse> listActiveCategories() {
        return menuCategoryRepository.findByActiveTrueOrderByDisplayOrderAscIdAsc().stream()
                .map(this::toCategoryResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<MenuItemResponse> searchMenuItems(
            Long categoryId,
            Long minPrice,
            Long maxPrice,
            Boolean available,
            String query,
            int page,
            int size,
            String sortParam) {

        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        Pageable pageable = PageRequest.of(safePage, safeSize, parseSort(sortParam));

        Specification<MenuItemEntity> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("active")));
            predicates.add(cb.isNull(root.get("deletedAt")));

            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (available != null) {
                predicates.add(cb.equal(root.get("available"), available));
            }
            if (query != null && !query.isBlank()) {
                // Rely on MySQL utf8mb4_unicode_ci collation for case- and accent-insensitive Vietnamese match
                predicates.add(cb.like(root.get("name"), "%" + query.trim() + "%"));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Page<MenuItemResponse> mapped = menuItemRepository.findAll(spec, pageable).map(this::toItemResponse);
        return PageResponse.from(mapped);
    }

    @Transactional(readOnly = true)
    public RestaurantInfoResponse getRestaurantInfo() {
        RestaurantInfoEntity info = restaurantInfoRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND, "Restaurant information has not been configured"));
        return new RestaurantInfoResponse(
                info.getId(),
                info.getName(),
                info.getDescription(),
                info.getAddress(),
                info.getPhone(),
                info.getEmail(),
                info.getLatitude(),
                info.getLongitude(),
                info.getOpeningHours()
        );
    }

    private Sort parseSort(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by(Sort.Direction.ASC, "id");
        }
        String[] parts = sortParam.split(",");
        String field = parts[0].trim();
        if (!ALLOWED_SORT_FIELDS.contains(field)) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "Unsupported sort field: " + field);
        }
        Sort.Direction direction = (parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim()))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return Sort.by(direction, field);
    }

    private MenuCategoryResponse toCategoryResponse(MenuCategoryEntity entity) {
        return new MenuCategoryResponse(
                entity.getId(),
                entity.getName(),
                entity.getSlug(),
                entity.getDescription(),
                entity.getDisplayOrder()
        );
    }

    private MenuItemResponse toItemResponse(MenuItemEntity entity) {
        return new MenuItemResponse(
                entity.getId(),
                entity.getCategory().getId(),
                entity.getCategory().getName(),
                entity.getName(),
                entity.getSlug(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getImageUrl(),
                entity.isAvailable(),
                entity.getSpicyLevel(),
                entity.getTags()
        );
    }
}

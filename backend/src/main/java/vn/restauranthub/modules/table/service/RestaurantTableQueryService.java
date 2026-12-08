package vn.restauranthub.modules.table.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.restauranthub.modules.table.api.RestaurantTableResponse;
import vn.restauranthub.modules.table.domain.RestaurantTableEntity;
import vn.restauranthub.modules.table.repository.RestaurantTableRepository;

@Service
public class RestaurantTableQueryService {

    private final RestaurantTableRepository restaurantTableRepository;

    public RestaurantTableQueryService(RestaurantTableRepository restaurantTableRepository) {
        this.restaurantTableRepository = restaurantTableRepository;
    }

    @Transactional(readOnly = true)
    public List<RestaurantTableResponse> listActiveTables() {
        return restaurantTableRepository.findByActiveTrueOrderByCodeAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    private RestaurantTableResponse toResponse(RestaurantTableEntity entity) {
        return new RestaurantTableResponse(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getCapacity(),
                entity.getFloorArea(),
                entity.getStatus().name(),
                entity.isActive()
        );
    }
}

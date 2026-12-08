package vn.restauranthub.modules.table.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.restauranthub.modules.table.domain.RestaurantTableEntity;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTableEntity, Long> {

    List<RestaurantTableEntity> findByActiveTrueOrderByCodeAsc();
}

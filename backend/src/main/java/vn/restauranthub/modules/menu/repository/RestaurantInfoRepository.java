package vn.restauranthub.modules.menu.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.restauranthub.modules.menu.domain.RestaurantInfoEntity;

public interface RestaurantInfoRepository extends JpaRepository<RestaurantInfoEntity, Long> {

    Optional<RestaurantInfoEntity> findFirstByOrderByIdAsc();
}

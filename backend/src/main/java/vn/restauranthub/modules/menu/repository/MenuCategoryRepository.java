package vn.restauranthub.modules.menu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.restauranthub.modules.menu.domain.MenuCategoryEntity;

public interface MenuCategoryRepository extends JpaRepository<MenuCategoryEntity, Long> {

    List<MenuCategoryEntity> findByActiveTrueOrderByDisplayOrderAscIdAsc();
}

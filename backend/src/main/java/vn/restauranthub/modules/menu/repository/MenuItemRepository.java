package vn.restauranthub.modules.menu.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.restauranthub.modules.menu.domain.MenuItemEntity;

public interface MenuItemRepository
        extends JpaRepository<MenuItemEntity, Long>, JpaSpecificationExecutor<MenuItemEntity> {

    @Override
    @EntityGraph(attributePaths = "category")
    Page<MenuItemEntity> findAll(Specification<MenuItemEntity> spec, Pageable pageable);
}

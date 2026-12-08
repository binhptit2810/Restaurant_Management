package vn.restauranthub.modules.user.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.restauranthub.common.security.Role;
import vn.restauranthub.modules.user.domain.RoleEntity;

public interface RoleRepository extends JpaRepository<RoleEntity, Long> {

    Optional<RoleEntity> findByCode(Role code);

    List<RoleEntity> findByIdIn(Collection<Long> ids);
}

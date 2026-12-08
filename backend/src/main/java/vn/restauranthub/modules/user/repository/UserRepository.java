package vn.restauranthub.modules.user.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.restauranthub.modules.user.domain.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsernameAndDeletedAtIsNull(String username);

    Optional<UserEntity> findByIdAndDeletedAtIsNull(Long id);

    List<UserEntity> findByDeletedAtIsNullOrderByIdAsc();

    boolean existsByUsername(String username);
}

package vn.restauranthub.modules.user.api;

import java.util.Optional;

public interface UserAccountFacade {

    Optional<UserAuthView> findByUsername(String username);

    Optional<UserAuthView> findById(Long userId);

    boolean existsByUsername(String username);

    UserAuthView createUser(CreateUserCommand command);
}

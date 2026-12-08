package vn.restauranthub.modules.user.api;

import java.util.Set;
import vn.restauranthub.common.security.Role;

public record CreateUserCommand(
        String username,
        String passwordHash,
        String fullName,
        String phone,
        String email,
        Set<Role> roles
) {
}

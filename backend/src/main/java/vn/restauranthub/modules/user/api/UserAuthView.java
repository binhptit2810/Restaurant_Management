package vn.restauranthub.modules.user.api;

import java.util.Set;
import vn.restauranthub.common.security.Role;

public record UserAuthView(
        Long id,
        String username,
        String passwordHash,
        String fullName,
        String phone,
        String email,
        boolean active,
        Set<Role> roles
) {
}

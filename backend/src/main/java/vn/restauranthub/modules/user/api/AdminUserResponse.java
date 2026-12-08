package vn.restauranthub.modules.user.api;

import java.time.Instant;
import java.util.List;

public record AdminUserResponse(
        Long id,
        String username,
        String fullName,
        String phone,
        String email,
        boolean active,
        List<String> roles,
        Instant createdAt
) {
}

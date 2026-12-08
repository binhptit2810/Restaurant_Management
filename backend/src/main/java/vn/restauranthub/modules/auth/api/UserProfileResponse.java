package vn.restauranthub.modules.auth.api;

import java.util.List;

public record UserProfileResponse(
        Long id,
        String username,
        String fullName,
        String phone,
        String email,
        List<String> roles
) {
}

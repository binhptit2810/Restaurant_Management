package vn.restauranthub.modules.auth.api;

import jakarta.validation.constraints.NotBlank;
import vn.restauranthub.common.security.Role;

public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password,
        Role expectedRole
) {
    public LoginRequest(String username, String password) {
        this(username, password, null);
    }
}

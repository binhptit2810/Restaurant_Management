package vn.restauranthub.modules.user.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.restauranthub.modules.user.service.UserAdminService;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "User", description = "Admin staff account creation and user management")
public class AdminUserController {

    private final UserAdminService userAdminService;

    public AdminUserController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @GetMapping
    @Operation(summary = "List all active user accounts (ADMIN only)")
    public ResponseEntity<List<AdminUserResponse>> listUsers() {
        return ResponseEntity.ok(userAdminService.listUsers());
    }

    @PostMapping
    @Operation(summary = "Create a staff account for non-customer roles (ADMIN only)")
    public ResponseEntity<AdminUserResponse> createStaffUser(
            @Valid @RequestBody CreateStaffUserRequest request) {
        AdminUserResponse created = userAdminService.createStaffUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}

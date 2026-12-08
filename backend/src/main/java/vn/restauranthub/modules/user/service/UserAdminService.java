package vn.restauranthub.modules.user.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.restauranthub.common.error.BusinessException;
import vn.restauranthub.common.error.ErrorCode;
import vn.restauranthub.common.security.Role;
import vn.restauranthub.modules.user.api.AdminUserResponse;
import vn.restauranthub.modules.user.api.CreateStaffUserRequest;
import vn.restauranthub.modules.user.api.CreateUserCommand;
import vn.restauranthub.modules.user.api.UserAccountFacade;
import vn.restauranthub.modules.user.api.UserAuthView;
import vn.restauranthub.modules.user.domain.RoleEntity;
import vn.restauranthub.modules.user.domain.UserEntity;
import vn.restauranthub.modules.user.domain.UserRoleEntity;
import vn.restauranthub.modules.user.repository.RoleRepository;
import vn.restauranthub.modules.user.repository.UserRepository;
import vn.restauranthub.modules.user.repository.UserRoleRepository;

@Service
public class UserAdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserAccountFacade userAccountFacade;
    private final PasswordEncoder passwordEncoder;

    public UserAdminService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            UserAccountFacade userAccountFacade,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.userAccountFacade = userAccountFacade;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> listUsers() {
        List<UserEntity> users = userRepository.findByDeletedAtIsNullOrderByIdAsc();
        if (users.isEmpty()) {
            return List.of();
        }

        List<Long> userIds = users.stream().map(UserEntity::getId).toList();
        List<UserRoleEntity> links = userRoleRepository.findByUserIdIn(userIds);
        Map<Long, Role> roleCodeById = roleRepository.findAll().stream()
                .collect(Collectors.toMap(RoleEntity::getId, RoleEntity::getCode));

        Map<Long, List<String>> rolesByUserId = new LinkedHashMap<>();
        for (UserRoleEntity link : links) {
            Role roleCode = roleCodeById.get(link.getRoleId());
            if (roleCode != null) {
                rolesByUserId.computeIfAbsent(link.getUserId(), k -> new ArrayList<>()).add(roleCode.name());
            }
        }

        return users.stream()
                .map(user -> {
                    List<String> sortedRoles = rolesByUserId.getOrDefault(user.getId(), List.of()).stream()
                            .sorted()
                            .toList();
                    return new AdminUserResponse(
                            user.getId(),
                            user.getUsername(),
                            user.getFullName(),
                            user.getPhone(),
                            user.getEmail(),
                            user.isActive(),
                            sortedRoles,
                            user.getCreatedAt()
                    );
                })
                .toList();
    }

    @Transactional
    public AdminUserResponse createStaffUser(CreateStaffUserRequest request) {
        if (request.role() == Role.CUSTOMER) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_RULE_VIOLATED,
                    "Customer accounts must self-register via /api/auth/register; admin creation is reserved for staff roles");
        }

        UserAuthView created = userAccountFacade.createUser(new CreateUserCommand(
                request.username().trim(),
                passwordEncoder.encode(request.password()),
                request.fullName().trim(),
                normalizeOptional(request.phone()),
                normalizeOptional(request.email()),
                Set.of(request.role())
        ));

        UserEntity persisted = userRepository.findByIdAndDeletedAtIsNull(created.id())
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Created user not found"));

        List<String> sortedRoles = created.roles().stream()
                .map(Enum::name)
                .sorted()
                .toList();

        return new AdminUserResponse(
                persisted.getId(),
                persisted.getUsername(),
                persisted.getFullName(),
                persisted.getPhone(),
                persisted.getEmail(),
                persisted.isActive(),
                sortedRoles,
                persisted.getCreatedAt()
        );
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

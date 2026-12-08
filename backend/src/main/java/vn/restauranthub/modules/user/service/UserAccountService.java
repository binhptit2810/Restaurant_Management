package vn.restauranthub.modules.user.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.restauranthub.common.error.BusinessException;
import vn.restauranthub.common.error.ErrorCode;
import vn.restauranthub.common.security.Role;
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
public class UserAccountService implements UserAccountFacade {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    public UserAccountService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAuthView> findByUsername(String username) {
        return userRepository.findByUsernameAndDeletedAtIsNull(username).map(this::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAuthView> findById(Long userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId).map(this::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    @Transactional
    public UserAuthView createUser(CreateUserCommand command) {
        if (userRepository.existsByUsername(command.username())) {
            throw new BusinessException(ErrorCode.CONFLICT, "Username already exists");
        }

        UserEntity user = new UserEntity();
        user.setUsername(command.username());
        user.setPasswordHash(command.passwordHash());
        user.setFullName(command.fullName());
        user.setPhone(command.phone());
        user.setEmail(command.email());
        user.setActive(true);
        UserEntity savedUser = userRepository.save(user);

        Set<Role> assignedRoles = new LinkedHashSet<>();
        for (Role roleCode : command.roles()) {
            RoleEntity roleEntity = roleRepository.findByCode(roleCode)
                    .orElseThrow(() -> new BusinessException(
                            ErrorCode.RESOURCE_NOT_FOUND, "Role not found: " + roleCode));
            UserRoleEntity link = new UserRoleEntity();
            link.setUserId(savedUser.getId());
            link.setRoleId(roleEntity.getId());
            userRoleRepository.save(link);
            assignedRoles.add(roleCode);
        }

        return new UserAuthView(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getPasswordHash(),
                savedUser.getFullName(),
                savedUser.getPhone(),
                savedUser.getEmail(),
                savedUser.isActive(),
                Set.copyOf(assignedRoles)
        );
    }

    private UserAuthView toView(UserEntity user) {
        List<Long> roleIds = userRoleRepository.findByUserId(user.getId()).stream()
                .map(UserRoleEntity::getRoleId)
                .toList();
        Set<Role> roles = roleIds.isEmpty()
                ? Set.of()
                : roleRepository.findByIdIn(roleIds).stream()
                        .map(RoleEntity::getCode)
                        .collect(Collectors.toUnmodifiableSet());
        return new UserAuthView(
                user.getId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getFullName(),
                user.getPhone(),
                user.getEmail(),
                user.isActive(),
                roles
        );
    }
}

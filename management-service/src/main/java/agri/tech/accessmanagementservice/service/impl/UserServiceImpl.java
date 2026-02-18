package agri.tech.accessmanagementservice.service.impl;

import agri.tech.accessmanagementservice.dto.ChangePasswordRequest;
import agri.tech.accessmanagementservice.dto.CreateUserRequest;
import agri.tech.accessmanagementservice.dto.ResetPasswordRequest;
import agri.tech.accessmanagementservice.dto.UpdateUserRequest;
import agri.tech.accessmanagementservice.dto.UserResponse;
import agri.tech.accessmanagementservice.entities.AppUsers;
import agri.tech.accessmanagementservice.entities.Role;
import agri.tech.accessmanagementservice.enums.RoleName;
import agri.tech.accessmanagementservice.exceptions.BusinessException;
import agri.tech.accessmanagementservice.repository.RoleRepository;
import agri.tech.accessmanagementservice.repository.UserRepository;
import agri.tech.accessmanagementservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw BusinessException.alreadyExists("User", "username", request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw BusinessException.alreadyExists("User", "email", request.getEmail());
        }

        AppUsers user = AppUsers.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .isActive(true)
                .isLocked(false)
                .roles(resolveRoles(request.getRoles()))
                .build();

        AppUsers savedUser = userRepository.save(user);
        return toUserResponse(savedUser);
    }

    @Override
    public UserResponse updateUser(UUID id, UpdateUserRequest request) {
        AppUsers user = findUserOrThrow(id);

        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw BusinessException.alreadyExists("User", "username", request.getUsername());
            }
            user.setUsername(request.getUsername());
        }

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw BusinessException.alreadyExists("User", "email", request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }

        if (request.getRoles() != null) {
            user.setRoles(resolveRoles(request.getRoles()));
        }

        AppUsers updatedUser = userRepository.save(user);
        return toUserResponse(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID id) {
        return toUserResponse(findUserOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        AppUsers user = userRepository.findByUsername(username)
                .orElseThrow(() -> BusinessException.notFound("User", "username", username));
        return toUserResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void activateUser(UUID id) {
        AppUsers user = findUserOrThrow(id);
        user.setActive(true);
        userRepository.save(user);
    }

    @Override
    public void deactivateUser(UUID id) {
        AppUsers user = findUserOrThrow(id);
        user.setActive(false);
        userRepository.save(user);
    }

    @Override
    public void lockUser(UUID id) {
        AppUsers user = findUserOrThrow(id);
        user.setLocked(true);
        userRepository.save(user);
    }

    @Override
    public void unlockUser(UUID id) {
        AppUsers user = findUserOrThrow(id);
        user.setLocked(false);
        userRepository.save(user);
    }

    @Override
    public void changePassword(UUID id, ChangePasswordRequest request) {
        AppUsers user = findUserOrThrow(id);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw BusinessException.badRequest("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public void resetPassword(UUID id, ResetPasswordRequest request) {
        AppUsers user = findUserOrThrow(id);
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    // --- Private helpers ---

    private AppUsers findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("User", "id", id));
    }

    private Set<Role> resolveRoles(Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            Role defaultRole = roleRepository.findByName(RoleName.VIEWER)
                    .orElseThrow(() -> BusinessException.notFound("Role", "name", "VIEWER"));
            return Set.of(defaultRole);
        }

        Set<Role> roles = new HashSet<>();
        for (String roleName : roleNames) {
            RoleName enumName;
            try {
                enumName = RoleName.valueOf(roleName.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw BusinessException.badRequest("Invalid role: " + roleName);
            }
            Role role = roleRepository.findByName(enumName)
                    .orElseThrow(() -> BusinessException.notFound("Role", "name", roleName));
            roles.add(role);
        }
        return roles;
    }

    private UserResponse toUserResponse(AppUsers user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .active(user.isActive())
                .locked(user.isLocked())
                .roles(roleNames)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}

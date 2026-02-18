package agri.tech.accessmanagementservice.service;

import agri.tech.accessmanagementservice.dto.ChangePasswordRequest;
import agri.tech.accessmanagementservice.dto.CreateUserRequest;
import agri.tech.accessmanagementservice.dto.ResetPasswordRequest;
import agri.tech.accessmanagementservice.dto.UpdateUserRequest;
import agri.tech.accessmanagementservice.dto.UserResponse;

import java.util.List;
import java.util.UUID;

public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    UserResponse updateUser(UUID id, UpdateUserRequest request);

    UserResponse getUserById(UUID id);

    UserResponse getUserByUsername(String username);

    List<UserResponse> listUsers();

    void activateUser(UUID id);

    void deactivateUser(UUID id);

    void lockUser(UUID id);

    void unlockUser(UUID id);

    void changePassword(UUID id, ChangePasswordRequest request);

    void resetPassword(UUID id, ResetPasswordRequest request);
}

package com.example.finance.service;

import com.example.finance.dto.RegisterRequest;
import com.example.finance.dto.UserResponse;
import com.example.finance.entity.Role;
import com.example.finance.entity.UserStatus;

import java.util.List;

public interface UserService {
    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse createUser(RegisterRequest request);

    UserResponse updateUser(Long id, RegisterRequest request);

    void deleteUser(Long id);

    UserResponse assignRole(Long id, Role role);

    UserResponse updateStatus(Long id, UserStatus status);
}

package com.example.finance.dto;

import com.example.finance.entity.Role;
import com.example.finance.entity.UserStatus;
import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object for returning user information.
 */
@Data
@Builder
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
    private UserStatus status;
}

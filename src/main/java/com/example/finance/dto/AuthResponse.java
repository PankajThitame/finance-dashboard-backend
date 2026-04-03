package com.example.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response object returned after successful login.
 * Contains the Access JWT and the Refresh Token for session management.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    // Short-lived JWT for API authorization
    private String token;

    // Long-lived token for rotating the access token
    private String refreshToken;

    // Basic user details for frontend display
    private UserResponse user;
}

package com.example.finance.service.impl;

import com.example.finance.dto.AuthResponse;
import com.example.finance.dto.LoginRequest;
import com.example.finance.dto.RegisterRequest;
import com.example.finance.dto.TokenRefreshRequest;
import com.example.finance.dto.TokenRefreshResponse;
import com.example.finance.dto.UserResponse;
import com.example.finance.entity.RefreshToken;
import com.example.finance.entity.Role;
import com.example.finance.entity.User;
import com.example.finance.entity.UserStatus;
import com.example.finance.exception.BadRequestException;
import com.example.finance.exception.RefreshTokenException;
import com.example.finance.repository.UserRepository;
import com.example.finance.security.JwtUtil;
import com.example.finance.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private UserDetailsService userDetailsService;
    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthServiceImpl authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L).email("test@bank.com").name("Test User")
                .password("encoded").role(Role.VIEWER).status(UserStatus.ACTIVE)
                .build();
    }

    @Test
    void register_NewEmail_ShouldReturnUserResponse() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("new@bank.com");
        request.setPassword("pass");
        request.setRole(Role.VIEWER);

        when(userRepository.existsByEmail("new@bank.com")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserResponse response = authService.register(request);
        assertEquals(1L, response.getId());
    }

    @Test
    void register_ExistingEmail_ShouldThrowException() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@bank.com");
        when(userRepository.existsByEmail("test@bank.com")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(request));
    }

    @Test
    void login_ValidCredentials_ShouldReturnAuthResponse() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@bank.com");
        request.setPassword("pass");

        UserDetails userDetails = mock(UserDetails.class);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("abcd-uuid");

        when(userDetailsService.loadUserByUsername("test@bank.com")).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("jwt-1234");
        when(userRepository.findByEmail("test@bank.com")).thenReturn(Optional.of(sampleUser));
        when(refreshTokenService.createRefreshToken(1L)).thenReturn(refreshToken);

        AuthResponse response = authService.login(request);
        assertEquals("jwt-1234", response.getToken());
        assertEquals("abcd-uuid", response.getRefreshToken());
    }

    @Test
    void refreshToken_ValidToken_ShouldReturnNewJwt() {
        TokenRefreshRequest request = new TokenRefreshRequest();
        request.setRefreshToken("abcd-uuid");

        RefreshToken rToken = new RefreshToken();
        rToken.setToken("abcd-uuid");
        rToken.setUser(sampleUser);

        UserDetails userDetails = mock(UserDetails.class);

        when(refreshTokenService.findByToken("abcd-uuid")).thenReturn(Optional.of(rToken));
        when(refreshTokenService.verifyExpiration(rToken)).thenReturn(rToken);
        when(userDetailsService.loadUserByUsername(sampleUser.getEmail())).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("new-jwt-5678");

        TokenRefreshResponse response = authService.refreshToken(request);
        assertEquals("new-jwt-5678", response.getAccessToken());
    }

    @Test
    void refreshToken_InvalidToken_ShouldThrowException() {
        TokenRefreshRequest request = new TokenRefreshRequest();
        request.setRefreshToken("xyz-uuid");
        when(refreshTokenService.findByToken("xyz-uuid")).thenReturn(Optional.empty());

        assertThrows(RefreshTokenException.class, () -> authService.refreshToken(request));
    }
}

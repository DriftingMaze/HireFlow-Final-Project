package com.hireflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.hireflow.config.JwtUtils;
import com.hireflow.dto.AuthDTO;
import com.hireflow.dto.UserDTO;
import com.hireflow.entities.User;
import com.hireflow.enums.UserRole;
import com.hireflow.exceptions.ApiException;
import com.hireflow.repository.RefreshTokenRepository;
import com.hireflow.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtils jwtUtils;
    @Mock
    private EmailService emailService;
    @Mock
    private UserService userService;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "refreshExpiryDays", 30L);
    }

    @Test
    void register_rejectsDuplicateEmail() {
        AuthDTO.RegisterRequest dto = new AuthDTO.RegisterRequest();
        dto.setFullName("Jane Doe");
        dto.setEmail("jane@example.com");
        dto.setPassword("Passw0rd");
        dto.setRole("Client");

        when(userRepository.existsByEmail("jane@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(dto))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    void register_createsUserAndIssuesTokens() {
        AuthDTO.RegisterRequest dto = new AuthDTO.RegisterRequest();
        dto.setFullName("Jane Doe");
        dto.setEmail("jane@example.com");
        dto.setPassword("Passw0rd");
        dto.setRole("Client");

        when(userRepository.existsByEmail("jane@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Passw0rd")).thenReturn("hashed-password");
        when(jwtUtils.generateToken(any(User.class))).thenReturn("jwt-token");
        when(userService.mapToDto(any(User.class))).thenReturn(new UserDTO.Response());

        AuthDTO.AuthResponse response = authService.register(dto);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getUser()).isNotNull();
    }

    @Test
    void login_rejectsWrongPassword() {
        User user = new User();
        user.setId(1L);
        user.setEmail("jane@example.com");
        user.setPassword("hashed-password");
        user.setRole(UserRole.Client);

        AuthDTO.LoginRequest dto = new AuthDTO.LoginRequest();
        dto.setEmail("jane@example.com");
        dto.setPassword("wrong-password");

        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "hashed-password")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(dto))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Invalid email or password");
    }
}

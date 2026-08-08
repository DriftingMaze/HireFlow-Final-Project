package com.hireflow.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hireflow.config.JwtUtils;
import com.hireflow.dto.AuthDTO;
import com.hireflow.entities.RefreshToken;
import com.hireflow.entities.User;
import com.hireflow.enums.UserRole;
import com.hireflow.exceptions.ApiException;
import com.hireflow.repository.RefreshTokenRepository;
import com.hireflow.repository.UserRepository;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserService userService;

    @Value("${jwt.refresh-expiry-days:30}")
    private long refreshExpiryDays;

    @Transactional
    public AuthDTO.AuthResponse register(AuthDTO.RegisterRequest dto) {

        if (!"Client".equals(dto.getRole()) && !"Freelancer".equals(dto.getRole())) {
            throw new ApiException("Role must be Client or Freelancer.");
        }

        String email = dto.getEmail().toLowerCase().trim();

        if (userRepository.existsByEmail(email)) {
            throw new ApiException("Email already registered.", HttpStatus.CONFLICT);
        }

        User user = new User();
        user.setFullName(dto.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setRole(UserRole.valueOf(dto.getRole()));

        userRepository.save(user);

        AuthDTO.AuthResponse response = new AuthDTO.AuthResponse();
        response.setToken(jwtUtils.generateToken(user));
        response.setRefreshToken(issueRefreshToken(user));
        response.setUser(userService.mapToDto(user));
        return response;
    }

    @Transactional
    public AuthDTO.AuthResponse login(AuthDTO.LoginRequest dto) {

        User user = userRepository.findByEmail(dto.getEmail().toLowerCase())
                .orElseThrow(() -> new ApiException("Invalid email or password.", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new ApiException("Invalid email or password.", HttpStatus.UNAUTHORIZED);
        }

        if (user.isBlocked()) {
            throw new ApiException("Your account has been blocked. Contact support.", HttpStatus.FORBIDDEN);
        }

        AuthDTO.AuthResponse response = new AuthDTO.AuthResponse();
        response.setToken(jwtUtils.generateToken(user));
        response.setRefreshToken(issueRefreshToken(user));
        response.setUser(userService.mapToDto(user));
        return response;
    }

    @Transactional
    public AuthDTO.AuthResponse refresh(AuthDTO.RefreshRequest dto) {
        RefreshToken existing = refreshTokenRepository.findByToken(dto.getRefreshToken())
                .orElseThrow(() -> new ApiException("Invalid refresh token.", HttpStatus.UNAUTHORIZED));

        if (existing.isRevoked() || existing.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ApiException("Refresh token expired or revoked. Please log in again.", HttpStatus.UNAUTHORIZED);
        }

        User user = existing.getUser();
        if (user.isBlocked()) {
            throw new ApiException("Your account has been blocked. Contact support.", HttpStatus.FORBIDDEN);
        }

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        AuthDTO.AuthResponse response = new AuthDTO.AuthResponse();
        response.setToken(jwtUtils.generateToken(user));
        response.setRefreshToken(issueRefreshToken(user));
        response.setUser(userService.mapToDto(user));
        return response;
    }

    @Transactional
    public String logout(AuthDTO.RefreshRequest dto) {
        refreshTokenRepository.findByToken(dto.getRefreshToken())
                .ifPresent(rt -> {
                    rt.setRevoked(true);
                    refreshTokenRepository.save(rt);
                });
        return "Logged out.";
    }

    private String issueRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString() + UUID.randomUUID().toString());
        refreshToken.setUser(user);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(refreshExpiryDays));
        refreshTokenRepository.save(refreshToken);
        return refreshToken.getToken();
    }

    @Transactional
    public String forgotPassword(AuthDTO.ForgotPasswordRequest dto) {

        User user = userRepository.findByEmail(dto.getRegisteredEmail().toLowerCase().trim())
                .orElseThrow(() -> new ApiException("No account is registered with that email address.", HttpStatus.NOT_FOUND));

        String token = UUID.randomUUID().toString().replace("-", "");
        user.setPasswordResetToken(token);
        user.setPasswordResetExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);

        String deliveryEmail = dto.getDeliveryEmail().toLowerCase().trim();
        String resetLink = "http://localhost:5173/reset-password?token=" + token + "&email=" + user.getEmail();
        boolean sent = emailService.sendPasswordResetEmail(deliveryEmail, resetLink);

        if (!sent) {
            throw new ApiException(
                    "We found your account, but the reset email could not be sent. Please check the server's email configuration and try again.",
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return "A password reset link has been sent to " + deliveryEmail + ".";
    }

    @Transactional
    public String resetPassword(AuthDTO.ResetPasswordRequest dto) {

        User user = userRepository.findByEmail(dto.getEmail().toLowerCase())
                .filter(u -> dto.getToken().equals(u.getPasswordResetToken()))
                .filter(u -> u.getPasswordResetExpiry() != null && u.getPasswordResetExpiry().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new ApiException("Invalid or expired reset token."));

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        user.setPasswordResetToken(null);
        user.setPasswordResetExpiry(null);
        userRepository.save(user);

        return "Password reset successfully.";
    }
}

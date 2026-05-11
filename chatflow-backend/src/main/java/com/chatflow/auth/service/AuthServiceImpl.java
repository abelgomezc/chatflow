package com.chatflow.auth.service;

import com.chatflow.auth.dto.AuthResponse;
import com.chatflow.auth.dto.LoginRequest;
import com.chatflow.auth.dto.RefreshRequest;
import com.chatflow.auth.dto.RegisterRequest;
import com.chatflow.auth.entity.RefreshToken;
import com.chatflow.auth.repository.RefreshTokenRepository;
import com.chatflow.auth.security.JwtService;
import com.chatflow.common.exception.AuthException;
import com.chatflow.user.dto.UserResponse;
import com.chatflow.user.entity.User;
import com.chatflow.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user: {}", request.username());

        // Validar que el username no existe
        if (userRepository.existsByUsername(request.username())) {
            throw AuthException.usernameAlreadyExists(request.username());
        }

        // Validar que el email no existe
        if (userRepository.existsByEmail(request.email())) {
            throw AuthException.emailAlreadyExists(request.email());
        }

        // Crear usuario
        User user = User.builder()
            .username(request.username())
            .email(request.email().toLowerCase())
            .passwordHash(passwordEncoder.encode(request.password()))
            .fullName(request.fullName())
            .build();

        user = userRepository.save(user);
        log.info("User registered successfully: {} (ID: {})", user.getUsername(), user.getId());

        // Generar tokens
        return generateAuthResponse(user);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for: {}", request.usernameOrEmail());

        // Buscar usuario por username o email
        User user = userRepository.findByUsername(request.usernameOrEmail())
            .or(() -> userRepository.findByEmail(request.usernameOrEmail().toLowerCase()))
            .orElseThrow(AuthException::invalidCredentials);

        // Verificar que el usuario esta activo
        if (!user.getActive()) {
            log.warn("Login attempt for inactive user: {}", user.getUsername());
            throw AuthException.invalidCredentials();
        }

        // Verificar contrasena
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            log.warn("Invalid password for user: {}", user.getUsername());
            throw AuthException.invalidCredentials();
        }

        // Revocar tokens anteriores del usuario
        refreshTokenRepository.revokeAllByUserId(user.getId());

        log.info("User logged in successfully: {} (ID: {})", user.getUsername(), user.getId());

        // Generar tokens
        return generateAuthResponse(user);
    }

    @Override
    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        log.debug("Refresh token request");

        // Buscar refresh token
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
            .orElseThrow(AuthException::refreshTokenNotFound);

        // Verificar que no esta revocado
        if (refreshToken.getRevoked()) {
            log.warn("Attempt to use revoked refresh token for user: {}", refreshToken.getUser().getUsername());
            throw AuthException.refreshTokenRevoked();
        }

        // Verificar que no ha expirado
        if (refreshToken.isExpired()) {
            log.warn("Attempt to use expired refresh token for user: {}", refreshToken.getUser().getUsername());
            throw AuthException.tokenExpired();
        }

        User user = refreshToken.getUser();

        // Verificar que el usuario esta activo
        if (!user.getActive()) {
            throw AuthException.invalidCredentials();
        }

        // Revocar el refresh token usado (rotation)
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        log.info("Token refreshed for user: {} (ID: {})", user.getUsername(), user.getId());

        // Generar nuevos tokens
        return generateAuthResponse(user);
    }

    @Override
    @Transactional
    public void logout(Long userId, String refreshToken) {
        log.info("Logout request for user ID: {}", userId);

        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenRepository.findByToken(refreshToken)
                .ifPresent(token -> {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                });
        }

        log.info("User logged out successfully: {}", userId);
    }

    private AuthResponse generateAuthResponse(User user) {
        // Generar access token
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getUsername());

        // Generar refresh token
        String refreshTokenValue = jwtService.generateRefreshToken();

        // Guardar refresh token en BD
        RefreshToken refreshToken = RefreshToken.builder()
            .user(user)
            .token(refreshTokenValue)
            .expiresAt(LocalDateTime.ofInstant(
                jwtService.getRefreshTokenExpirationDate().toInstant(),
                ZoneId.systemDefault()
            ))
            .build();

        refreshTokenRepository.save(refreshToken);

        return AuthResponse.of(
            accessToken,
            refreshTokenValue,
            jwtService.getAccessTokenExpiration(),
            UserResponse.fromEntity(user)
        );
    }
}

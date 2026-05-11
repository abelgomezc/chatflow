package com.chatflow.auth.service;

import com.chatflow.auth.dto.AuthResponse;
import com.chatflow.auth.dto.LoginRequest;
import com.chatflow.auth.dto.RefreshRequest;
import com.chatflow.auth.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshRequest request);

    void logout(Long userId, String refreshToken);
}

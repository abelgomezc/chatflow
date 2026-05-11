package com.chatflow.common.exception;

import org.springframework.http.HttpStatus;

public class AuthException extends ChatFlowException {

    public AuthException(String code, String message) {
        super(code, message, HttpStatus.UNAUTHORIZED);
    }

    public AuthException(String code, String message, HttpStatus status) {
        super(code, message, status);
    }

    public static AuthException invalidCredentials() {
        return new AuthException("INVALID_CREDENTIALS", "Credenciales invalidas");
    }

    public static AuthException invalidToken() {
        return new AuthException("INVALID_TOKEN", "Token invalido o expirado");
    }

    public static AuthException tokenExpired() {
        return new AuthException("TOKEN_EXPIRED", "El token ha expirado");
    }

    public static AuthException refreshTokenNotFound() {
        return new AuthException("REFRESH_TOKEN_NOT_FOUND", "Refresh token no encontrado");
    }

    public static AuthException refreshTokenRevoked() {
        return new AuthException("REFRESH_TOKEN_REVOKED", "Refresh token ha sido revocado");
    }

    public static AuthException usernameAlreadyExists(String username) {
        return new AuthException("USERNAME_EXISTS",
            "El nombre de usuario '" + username + "' ya esta en uso", HttpStatus.CONFLICT);
    }

    public static AuthException emailAlreadyExists(String email) {
        return new AuthException("EMAIL_EXISTS",
            "El correo '" + email + "' ya esta registrado", HttpStatus.CONFLICT);
    }
}

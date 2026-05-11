package com.chatflow.common.exception;

import org.springframework.http.HttpStatus;

public class UserNotFoundException extends ChatFlowException {

    public UserNotFoundException(String message) {
        super("USER_NOT_FOUND", message, HttpStatus.NOT_FOUND);
    }

    public static UserNotFoundException byId(Long id) {
        return new UserNotFoundException("Usuario con ID " + id + " no encontrado");
    }

    public static UserNotFoundException byUsername(String username) {
        return new UserNotFoundException("Usuario '" + username + "' no encontrado");
    }

    public static UserNotFoundException byEmail(String email) {
        return new UserNotFoundException("Usuario con correo '" + email + "' no encontrado");
    }
}

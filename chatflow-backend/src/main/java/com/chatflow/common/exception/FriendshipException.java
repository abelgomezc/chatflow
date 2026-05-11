package com.chatflow.common.exception;

import org.springframework.http.HttpStatus;

public class FriendshipException extends ChatFlowException {

    public FriendshipException(String code, String message, HttpStatus status) {
        super(code, message, status);
    }

    public static FriendshipException alreadyFriends(Long userId) {
        return new FriendshipException("ALREADY_FRIENDS",
            "Ya eres amigo del usuario " + userId, HttpStatus.CONFLICT);
    }

    public static FriendshipException requestAlreadySent(Long userId) {
        return new FriendshipException("REQUEST_ALREADY_SENT",
            "Ya enviaste una solicitud de amistad al usuario " + userId, HttpStatus.CONFLICT);
    }

    public static FriendshipException requestNotFound(Long userId) {
        return new FriendshipException("REQUEST_NOT_FOUND",
            "No existe solicitud de amistad del usuario " + userId, HttpStatus.NOT_FOUND);
    }

    public static FriendshipException cannotAddSelf() {
        return new FriendshipException("CANNOT_ADD_SELF",
            "No puedes enviarte una solicitud de amistad a ti mismo", HttpStatus.BAD_REQUEST);
    }

    public static FriendshipException userBlocked(Long userId) {
        return new FriendshipException("USER_BLOCKED",
            "El usuario " + userId + " esta bloqueado", HttpStatus.FORBIDDEN);
    }

    public static FriendshipException blockedByUser(Long userId) {
        return new FriendshipException("BLOCKED_BY_USER",
            "Has sido bloqueado por el usuario " + userId, HttpStatus.FORBIDDEN);
    }

    public static FriendshipException notFriends(Long userId) {
        return new FriendshipException("NOT_FRIENDS",
            "No eres amigo del usuario " + userId, HttpStatus.BAD_REQUEST);
    }
}

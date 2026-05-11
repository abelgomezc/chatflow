package com.chatflow.common.exception;

import org.springframework.http.HttpStatus;

public class MessageException extends ChatFlowException {

    public MessageException(String code, String message, HttpStatus status) {
        super(code, message, status);
    }

    public static MessageException conversationNotFound(Long conversationId) {
        return new MessageException("CONVERSATION_NOT_FOUND",
            "Conversacion " + conversationId + " no encontrada", HttpStatus.NOT_FOUND);
    }

    public static MessageException messageNotFound(Long messageId) {
        return new MessageException("MESSAGE_NOT_FOUND",
            "Mensaje " + messageId + " no encontrado", HttpStatus.NOT_FOUND);
    }

    public static MessageException notParticipant(Long conversationId) {
        return new MessageException("NOT_PARTICIPANT",
            "No eres participante de la conversacion " + conversationId, HttpStatus.FORBIDDEN);
    }

    public static MessageException cannotDeleteMessage() {
        return new MessageException("CANNOT_DELETE_MESSAGE",
            "No tienes permiso para eliminar este mensaje", HttpStatus.FORBIDDEN);
    }

    public static MessageException messageTooLong(int maxLength) {
        return new MessageException("MESSAGE_TOO_LONG",
            "El mensaje excede el limite de " + maxLength + " caracteres", HttpStatus.BAD_REQUEST);
    }

    public static MessageException emptyMessage() {
        return new MessageException("EMPTY_MESSAGE",
            "El mensaje no puede estar vacio", HttpStatus.BAD_REQUEST);
    }

    public static MessageException duplicateMessage(String clientMessageId) {
        return new MessageException("DUPLICATE_MESSAGE",
            "Mensaje duplicado con ID cliente: " + clientMessageId, HttpStatus.CONFLICT);
    }
}

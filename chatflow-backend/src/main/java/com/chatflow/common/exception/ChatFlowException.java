package com.chatflow.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ChatFlowException extends RuntimeException {

    private final String code;
    private final HttpStatus status;

    public ChatFlowException(String code, String message, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public ChatFlowException(String code, String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.status = status;
    }
}

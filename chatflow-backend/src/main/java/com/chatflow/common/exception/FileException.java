package com.chatflow.common.exception;

import org.springframework.http.HttpStatus;

public class FileException extends ChatFlowException {

    public FileException(String code, String message, HttpStatus status) {
        super(code, message, status);
    }

    public FileException(String code, String message, HttpStatus status, Throwable cause) {
        super(code, message, status, cause);
    }

    public static FileException fileTooLarge(long maxSize) {
        long maxSizeMB = maxSize / (1024 * 1024);
        return new FileException("FILE_TOO_LARGE",
            "El archivo excede el tamano maximo permitido de " + maxSizeMB + " MB",
            HttpStatus.PAYLOAD_TOO_LARGE);
    }

    public static FileException invalidFileType(String mimeType) {
        return new FileException("INVALID_FILE_TYPE",
            "Tipo de archivo no permitido: " + mimeType, HttpStatus.BAD_REQUEST);
    }

    public static FileException uploadFailed(String reason) {
        return new FileException("UPLOAD_FAILED",
            "Error al subir el archivo: " + reason, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public static FileException uploadFailed(String reason, Throwable cause) {
        return new FileException("UPLOAD_FAILED",
            "Error al subir el archivo: " + reason, HttpStatus.INTERNAL_SERVER_ERROR, cause);
    }

    public static FileException fileNotFound(String fileName) {
        return new FileException("FILE_NOT_FOUND",
            "Archivo no encontrado: " + fileName, HttpStatus.NOT_FOUND);
    }

    public static FileException emptyFile() {
        return new FileException("EMPTY_FILE",
            "El archivo esta vacio", HttpStatus.BAD_REQUEST);
    }

    public static FileException thumbnailGenerationFailed(Throwable cause) {
        return new FileException("THUMBNAIL_FAILED",
            "Error al generar la miniatura", HttpStatus.INTERNAL_SERVER_ERROR, cause);
    }
}

package com.chatflow.file.dto;

public record FileUploadResponse(
    String fileUrl,
    String thumbnailUrl,
    String fileName,
    Long fileSize,
    String mimeType
) {
    public static FileUploadResponse of(String fileUrl, String fileName, Long fileSize, String mimeType) {
        return new FileUploadResponse(fileUrl, null, fileName, fileSize, mimeType);
    }

    public static FileUploadResponse withThumbnail(String fileUrl, String thumbnailUrl, String fileName, Long fileSize, String mimeType) {
        return new FileUploadResponse(fileUrl, thumbnailUrl, fileName, fileSize, mimeType);
    }
}

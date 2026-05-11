package com.chatflow.file.service;

import com.chatflow.file.dto.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    FileUploadResponse uploadFile(MultipartFile file, Long userId);

    String uploadAvatar(MultipartFile file, Long userId);

    void deleteFile(String fileUrl);

    String getFileUrl(String objectName);
}

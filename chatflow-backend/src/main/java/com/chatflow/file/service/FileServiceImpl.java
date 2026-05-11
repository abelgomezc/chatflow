package com.chatflow.file.service;

import com.chatflow.common.exception.FileException;
import com.chatflow.file.dto.FileUploadResponse;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final MinioClient minioClient;
    private final FileValidator fileValidator;
    private final ImageThumbnailService thumbnailService;

    @Value("${chatflow.minio.bucket-files}")
    private String bucketFiles;

    @Value("${chatflow.minio.bucket-thumbnails}")
    private String bucketThumbnails;

    @Value("${chatflow.minio.endpoint}")
    private String minioEndpoint;

    @Override
    public FileUploadResponse uploadFile(MultipartFile file, Long userId) {
        fileValidator.validate(file);

        String originalFilename = file.getOriginalFilename();
        String contentType = file.getContentType();
        long fileSize = file.getSize();

        // Generar nombre unico
        String objectName = generateObjectName(userId, originalFilename);

        try {
            // Subir archivo principal
            InputStream inputStream = file.getInputStream();
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(bucketFiles)
                    .object(objectName)
                    .stream(inputStream, fileSize, -1)
                    .contentType(contentType)
                    .build()
            );

            String fileUrl = buildFileUrl(bucketFiles, objectName);
            log.info("File uploaded: {} by user {}", objectName, userId);

            // Si es imagen, generar thumbnail
            if (fileValidator.isImage(contentType)) {
                try {
                    byte[] thumbnailBytes = thumbnailService.generateThumbnail(
                        file.getInputStream(), contentType
                    );

                    String thumbnailName = "thumb_" + objectName;
                    minioClient.putObject(
                        PutObjectArgs.builder()
                            .bucket(bucketThumbnails)
                            .object(thumbnailName)
                            .stream(new ByteArrayInputStream(thumbnailBytes), thumbnailBytes.length, -1)
                            .contentType(contentType)
                            .build()
                    );

                    String thumbnailUrl = buildFileUrl(bucketThumbnails, thumbnailName);
                    log.info("Thumbnail generated: {} for file {}", thumbnailName, objectName);

                    return FileUploadResponse.withThumbnail(fileUrl, thumbnailUrl, originalFilename, fileSize, contentType);
                } catch (Exception e) {
                    log.warn("Could not generate thumbnail for {}: {}", objectName, e.getMessage());
                }
            }

            return FileUploadResponse.of(fileUrl, originalFilename, fileSize, contentType);

        } catch (Exception e) {
            log.error("Error uploading file: {}", e.getMessage());
            throw FileException.uploadFailed(e.getMessage(), e);
        }
    }

    @Override
    public String uploadAvatar(MultipartFile file, Long userId) {
        fileValidator.validateImage(file);

        String contentType = file.getContentType();
        String extension = getExtension(file.getOriginalFilename());
        String objectName = "avatars/" + userId + "_" + System.currentTimeMillis() + extension;

        try {
            // Generar thumbnail del avatar (200x200)
            byte[] avatarBytes = thumbnailService.generateThumbnail(file.getInputStream(), contentType);

            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(bucketFiles)
                    .object(objectName)
                    .stream(new ByteArrayInputStream(avatarBytes), avatarBytes.length, -1)
                    .contentType(contentType)
                    .build()
            );

            String avatarUrl = buildFileUrl(bucketFiles, objectName);
            log.info("Avatar uploaded for user {}: {}", userId, objectName);

            return avatarUrl;

        } catch (Exception e) {
            log.error("Error uploading avatar: {}", e.getMessage());
            throw FileException.uploadFailed(e.getMessage(), e);
        }
    }

    @Override
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            return;
        }

        try {
            // Extraer bucket y objectName de la URL
            String path = fileUrl.replace(minioEndpoint + "/", "");
            int slashIndex = path.indexOf('/');
            if (slashIndex > 0) {
                String bucket = path.substring(0, slashIndex);
                String objectName = path.substring(slashIndex + 1);

                minioClient.removeObject(
                    RemoveObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .build()
                );

                log.info("File deleted: {}/{}", bucket, objectName);
            }
        } catch (Exception e) {
            log.warn("Could not delete file {}: {}", fileUrl, e.getMessage());
        }
    }

    @Override
    public String getFileUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(bucketFiles)
                    .object(objectName)
                    .expiry(60 * 60 * 24) // 24 horas
                    .build()
            );
        } catch (Exception e) {
            log.error("Error generating presigned URL: {}", e.getMessage());
            throw FileException.uploadFailed("Could not generate URL", e);
        }
    }

    private String generateObjectName(Long userId, String originalFilename) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        String extension = getExtension(originalFilename);
        return String.format("%d/%s_%s%s", userId, timestamp, uniqueId, extension);
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    private String buildFileUrl(String bucket, String objectName) {
        return String.format("%s/%s/%s", minioEndpoint, bucket, objectName);
    }
}

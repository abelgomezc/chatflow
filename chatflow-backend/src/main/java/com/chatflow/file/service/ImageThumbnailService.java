package com.chatflow.file.service;

import com.chatflow.common.exception.FileException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Service
public class ImageThumbnailService {

    private static final int THUMBNAIL_SIZE = 200;

    public byte[] generateThumbnail(InputStream inputStream, String contentType) {
        try {
            BufferedImage originalImage = ImageIO.read(inputStream);
            if (originalImage == null) {
                throw new IOException("Could not read image");
            }

            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();

            // Calcular dimensiones manteniendo la proporcion
            int targetWidth, targetHeight;
            if (originalWidth > originalHeight) {
                targetWidth = THUMBNAIL_SIZE;
                targetHeight = (int) ((double) originalHeight / originalWidth * THUMBNAIL_SIZE);
            } else {
                targetHeight = THUMBNAIL_SIZE;
                targetWidth = (int) ((double) originalWidth / originalHeight * THUMBNAIL_SIZE);
            }

            // Crear thumbnail
            Image scaledImage = originalImage.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
            BufferedImage thumbnail = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);

            Graphics2D g2d = thumbnail.createGraphics();
            g2d.drawImage(scaledImage, 0, 0, null);
            g2d.dispose();

            // Convertir a bytes
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            String formatName = getFormatFromContentType(contentType);
            ImageIO.write(thumbnail, formatName, baos);

            log.debug("Generated thumbnail: {}x{} from {}x{}", targetWidth, targetHeight, originalWidth, originalHeight);
            return baos.toByteArray();

        } catch (IOException e) {
            log.error("Error generating thumbnail: {}", e.getMessage());
            throw FileException.thumbnailGenerationFailed(e);
        }
    }

    public byte[] generateThumbnail(byte[] imageBytes, String contentType) {
        return generateThumbnail(new ByteArrayInputStream(imageBytes), contentType);
    }

    private String getFormatFromContentType(String contentType) {
        if (contentType == null) {
            return "jpg";
        }
        return switch (contentType.toLowerCase()) {
            case "image/png" -> "png";
            case "image/gif" -> "gif";
            case "image/webp" -> "webp";
            default -> "jpg";
        };
    }
}

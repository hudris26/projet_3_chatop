package com.chatop.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RentalImageStorageService {

    private final Path uploadDirectory =
            Path.of("uploads").toAbsolutePath().normalize();

    private final String publicBaseUrl;

    public RentalImageStorageService(@Value("${app.public-base-url:http://localhost:8080/api}") String publicBaseUrl) {
        this.publicBaseUrl = publicBaseUrl.replaceAll("/+$", "");
    }

    public String store(MultipartFile picture) {
        if (picture == null || picture.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A picture is required");
        }

        String contentType = picture.getContentType();
        String extension = switch (contentType == null ? "" : contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unsupported image type");
        };

        String filename = UUID.randomUUID() + extension;
        Path destination = uploadDirectory.resolve(filename);

        try {
            Files.createDirectories(uploadDirectory);
            picture.transferTo(destination.toFile());
        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not save the picture",
                    exception);
        }

        return publicBaseUrl + "/uploads/" + filename;
    }
}
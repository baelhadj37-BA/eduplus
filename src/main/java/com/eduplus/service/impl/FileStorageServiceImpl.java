package com.eduplus.service.impl;

import com.eduplus.exception.FileStorageException;
import com.eduplus.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${application.upload.dir}")
    private String uploadDir;

    @Override
    public String storeFile(MultipartFile file, String subDirectory) {
        try {
            // Créer le dossier si inexistant
            Path uploadPath = Paths.get(uploadDir + subDirectory);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Générer un nom unique
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);

            // Copier le fichier
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return subDirectory + "/" + fileName;

        } catch (IOException ex) {
            throw new FileStorageException("Impossible de stocker le fichier", ex);
        }
    }

    @Override
    public void deleteFile(String filePath) {
        try {
            Path path = Paths.get(uploadDir + filePath);
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            throw new FileStorageException("Impossible de supprimer le fichier", ex);
        }
    }

    @Override
    public void validateImageFile(MultipartFile file) {
        List<String> allowedTypes = Arrays.asList(
                "image/jpeg", "image/png", "image/jpg"
        );
        if (!allowedTypes.contains(file.getContentType())) {
            throw new FileStorageException(
                    "Format invalide. Formats acceptés : JPG, JPEG, PNG"
            );
        }
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new FileStorageException(
                    "Fichier trop volumineux. Taille maximale : 2 Mo"
            );
        }
    }

    @Override
    public void validatePdfFile(MultipartFile file) {
        if (!"application/pdf".equals(file.getContentType())) {
            throw new FileStorageException(
                    "Format invalide. Seuls les fichiers PDF sont acceptés"
            );
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new FileStorageException(
                    "Fichier trop volumineux. Taille maximale : 5 Mo"
            );
        }
    }
}
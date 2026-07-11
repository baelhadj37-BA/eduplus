package com.eduplus.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String storeFile(MultipartFile file, String subDirectory);
    void deleteFile(String filePath);
    void validateImageFile(MultipartFile file);
    void validatePdfFile(MultipartFile file);
}
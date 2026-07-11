package com.eduplus.service;

import com.eduplus.dto.request.EtudiantRequest;
import com.eduplus.dto.response.EtudiantResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface EtudiantService {
    EtudiantResponse create(EtudiantRequest request);
    EtudiantResponse findById(Long id);
    Page<EtudiantResponse> findAll(Pageable pageable);
    EtudiantResponse update(Long id, EtudiantRequest request);
    void delete(Long id);
    EtudiantResponse uploadPhoto(Long id, MultipartFile file);
    EtudiantResponse uploadDocument(Long id, MultipartFile file);
}
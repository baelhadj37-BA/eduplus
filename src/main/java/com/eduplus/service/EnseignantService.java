package com.eduplus.service;

import com.eduplus.dto.request.EnseignantRequest;
import com.eduplus.dto.response.EnseignantResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface EnseignantService {
    EnseignantResponse create(EnseignantRequest request);
    EnseignantResponse findById(Long id);
    Page<EnseignantResponse> findAll(Pageable pageable);
    EnseignantResponse update(Long id, EnseignantRequest request);
    void delete(Long id);
    EnseignantResponse uploadPhoto(Long id, MultipartFile file);
}
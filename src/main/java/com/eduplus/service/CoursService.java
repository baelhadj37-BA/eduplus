package com.eduplus.service;

import com.eduplus.dto.request.CoursRequest;
import com.eduplus.dto.request.InscriptionRequest;
import com.eduplus.dto.response.CoursResponse;
import com.eduplus.dto.response.InscriptionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CoursService {
    CoursResponse create(CoursRequest request);
    CoursResponse findById(Long id);
    Page<CoursResponse> findAll(Pageable pageable);
    CoursResponse update(Long id, CoursRequest request);
    void delete(Long id);
    InscriptionResponse inscrire(InscriptionRequest request);
    List<InscriptionResponse> findInscriptionsByEtudiant(Long etudiantId);
}
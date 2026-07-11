package com.eduplus.controller;

import com.eduplus.dto.request.CoursRequest;
import com.eduplus.dto.request.InscriptionRequest;
import com.eduplus.dto.response.CoursResponse;
import com.eduplus.dto.response.InscriptionResponse;
import com.eduplus.service.CoursService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CoursController {

    private final CoursService coursService;

    @GetMapping("/cours")
    public ResponseEntity<Page<CoursResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(coursService.findAll(pageable));
    }

    @GetMapping("/cours/{id}")
    public ResponseEntity<CoursResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(coursService.findById(id));
    }

    @PostMapping("/cours")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CoursResponse> create(
            @Valid @RequestBody CoursRequest request) {
        return ResponseEntity.ok(coursService.create(request));
    }

    @PutMapping("/cours/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CoursResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CoursRequest request) {
        return ResponseEntity.ok(coursService.update(id, request));
    }

    @DeleteMapping("/cours/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        coursService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/inscriptions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InscriptionResponse> inscrire(
            @Valid @RequestBody InscriptionRequest request) {
        return ResponseEntity.ok(coursService.inscrire(request));
    }

    @GetMapping("/inscriptions/etudiant/{etudiantId}")
    public ResponseEntity<List<InscriptionResponse>> findInscriptionsByEtudiant(
            @PathVariable Long etudiantId) {
        return ResponseEntity.ok(coursService.findInscriptionsByEtudiant(etudiantId));
    }
}
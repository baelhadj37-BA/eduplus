package com.eduplus.service.impl;

import com.eduplus.dto.request.CoursRequest;
import com.eduplus.dto.request.InscriptionRequest;
import com.eduplus.dto.response.CoursResponse;
import com.eduplus.dto.response.InscriptionResponse;
import com.eduplus.entity.Cours;
import com.eduplus.entity.Enseignant;
import com.eduplus.entity.Etudiant;
import com.eduplus.entity.Inscription;
import com.eduplus.exception.ResourceNotFoundException;
import com.eduplus.repository.CoursRepository;
import com.eduplus.repository.EnseignantRepository;
import com.eduplus.repository.EtudiantRepository;
import com.eduplus.repository.InscriptionRepository;
import com.eduplus.service.CoursService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CoursServiceImpl implements CoursService {

    private final CoursRepository coursRepository;
    private final EnseignantRepository enseignantRepository;
    private final EtudiantRepository etudiantRepository;
    private final InscriptionRepository inscriptionRepository;

    @Override
    public CoursResponse create(CoursRequest request) {
        Cours cours = Cours.builder()
                .titre(request.getTitre())
                .description(request.getDescription())
                .credits(request.getCredits())
                .build();

        if (request.getEnseignantId() != null) {
            Enseignant enseignant = enseignantRepository.findById(request.getEnseignantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Enseignant", request.getEnseignantId()));
            cours.setEnseignant(enseignant);
        }

        coursRepository.save(cours);
        return mapToResponse(cours);
    }

    @Override
    public CoursResponse findById(Long id) {
        Cours cours = coursRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cours", id));
        return mapToResponse(cours);
    }

    @Override
    public Page<CoursResponse> findAll(Pageable pageable) {
        return coursRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public CoursResponse update(Long id, CoursRequest request) {
        Cours cours = coursRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cours", id));

        cours.setTitre(request.getTitre());
        cours.setDescription(request.getDescription());
        cours.setCredits(request.getCredits());

        if (request.getEnseignantId() != null) {
            Enseignant enseignant = enseignantRepository.findById(request.getEnseignantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Enseignant", request.getEnseignantId()));
            cours.setEnseignant(enseignant);
        }

        coursRepository.save(cours);
        return mapToResponse(cours);
    }

    @Override
    public void delete(Long id) {
        Cours cours = coursRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cours", id));
        coursRepository.delete(cours);
    }

    @Override
    public InscriptionResponse inscrire(InscriptionRequest request) {
        if (inscriptionRepository.existsByEtudiantIdAndCoursId(
                request.getEtudiantId(), request.getCoursId())) {
            throw new RuntimeException("Etudiant déjà inscrit à ce cours");
        }

        Etudiant etudiant = etudiantRepository.findById(request.getEtudiantId())
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", request.getEtudiantId()));

        Cours cours = coursRepository.findById(request.getCoursId())
                .orElseThrow(() -> new ResourceNotFoundException("Cours", request.getCoursId()));

        Inscription inscription = Inscription.builder()
                .etudiant(etudiant)
                .cours(cours)
                .dateInscription(LocalDate.now())
                .statut("ACTIF")
                .build();

        inscriptionRepository.save(inscription);
        return mapInscriptionToResponse(inscription);
    }

    @Override
    public List<InscriptionResponse> findInscriptionsByEtudiant(Long etudiantId) {
        return inscriptionRepository.findByEtudiantId(etudiantId)
                .stream()
                .map(this::mapInscriptionToResponse)
                .collect(Collectors.toList());
    }

    private CoursResponse mapToResponse(Cours cours) {
        CoursResponse.CoursResponseBuilder builder = CoursResponse.builder()
                .id(cours.getId())
                .titre(cours.getTitre())
                .description(cours.getDescription())
                .credits(cours.getCredits());

        if (cours.getEnseignant() != null) {
            builder.enseignantNom(cours.getEnseignant().getUser().getNom());
            builder.enseignantPrenom(cours.getEnseignant().getUser().getPrenom());
        }

        return builder.build();
    }

    private InscriptionResponse mapInscriptionToResponse(Inscription inscription) {
        return InscriptionResponse.builder()
                .id(inscription.getId())
                .dateInscription(inscription.getDateInscription())
                .statut(inscription.getStatut())
                .etudiantNom(inscription.getEtudiant().getUser().getNom())
                .etudiantPrenom(inscription.getEtudiant().getUser().getPrenom())
                .etudiantMatricule(inscription.getEtudiant().getMatricule())
                .coursTitre(inscription.getCours().getTitre())
                .coursCredits(inscription.getCours().getCredits())
                .build();
    }
}
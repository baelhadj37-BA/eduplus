package com.eduplus.service.impl;

import com.eduplus.dto.request.EtudiantRequest;
import com.eduplus.dto.response.EtudiantResponse;
import com.eduplus.entity.Etudiant;
import com.eduplus.entity.Role;
import com.eduplus.entity.User;
import com.eduplus.exception.ResourceNotFoundException;
import com.eduplus.repository.EtudiantRepository;
import com.eduplus.repository.RoleRepository;
import com.eduplus.repository.UserRepository;
import com.eduplus.service.EtudiantService;
import com.eduplus.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class EtudiantServiceImpl implements EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    @Override
    public EtudiantResponse create(EtudiantRequest request) {
        // Vérifier email unique
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email déjà utilisé");
        }
        // Vérifier matricule unique
        if (etudiantRepository.existsByMatricule(request.getMatricule())) {
            throw new RuntimeException("Matricule déjà utilisé");
        }

        // Récupérer le rôle ETUDIANT
        Role role = roleRepository.findByNom(Role.RoleName.ETUDIANT)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle ETUDIANT non trouvé"));

        // Créer l'utilisateur
        User user = User.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .email(request.getEmail())
                .motDePasse(passwordEncoder.encode(request.getMotDePasse()))
                .role(role)
                .build();
        userRepository.save(user);

        // Créer l'étudiant
        Etudiant etudiant = Etudiant.builder()
                .matricule(request.getMatricule())
                .filiere(request.getFiliere())
                .user(user)
                .build();
        etudiantRepository.save(etudiant);

        return mapToResponse(etudiant);
    }

    @Override
    public EtudiantResponse findById(Long id) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));
        return mapToResponse(etudiant);
    }

    @Override
    public Page<EtudiantResponse> findAll(Pageable pageable) {
        return etudiantRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public EtudiantResponse update(Long id, EtudiantRequest request) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));

        etudiant.setFiliere(request.getFiliere());
        etudiant.setMatricule(request.getMatricule());
        etudiant.getUser().setNom(request.getNom());
        etudiant.getUser().setPrenom(request.getPrenom());
        etudiantRepository.save(etudiant);

        return mapToResponse(etudiant);
    }

    @Override
    public void delete(Long id) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));
        etudiantRepository.delete(etudiant);
    }

    @Override
    public EtudiantResponse uploadPhoto(Long id, MultipartFile file) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));

        fileStorageService.validateImageFile(file);
        String photoUrl = fileStorageService.storeFile(file, "photos");

        etudiant.getUser().setPhotoUrl(photoUrl);
        etudiantRepository.save(etudiant);

        return mapToResponse(etudiant);
    }

    @Override
    public EtudiantResponse uploadDocument(Long id, MultipartFile file) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));

        fileStorageService.validatePdfFile(file);
        String documentUrl = fileStorageService.storeFile(file, "documents");

        etudiant.setDocumentUrl(documentUrl);
        etudiantRepository.save(etudiant);

        return mapToResponse(etudiant);
    }

    // Convertir Etudiant → EtudiantResponse
    private EtudiantResponse mapToResponse(Etudiant etudiant) {
        return EtudiantResponse.builder()
                .id(etudiant.getId())
                .nom(etudiant.getUser().getNom())
                .prenom(etudiant.getUser().getPrenom())
                .email(etudiant.getUser().getEmail())
                .matricule(etudiant.getMatricule())
                .filiere(etudiant.getFiliere())
                .photoUrl(etudiant.getUser().getPhotoUrl())
                .documentUrl(etudiant.getDocumentUrl())
                .build();
    }
}
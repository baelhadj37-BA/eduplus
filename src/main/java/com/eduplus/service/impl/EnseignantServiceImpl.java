package com.eduplus.service.impl;

import com.eduplus.dto.request.EnseignantRequest;
import com.eduplus.dto.response.EnseignantResponse;
import com.eduplus.entity.Enseignant;
import com.eduplus.entity.Role;
import com.eduplus.entity.User;
import com.eduplus.exception.EmailAlreadyExistsException;
import com.eduplus.exception.ResourceNotFoundException;
import com.eduplus.repository.EnseignantRepository;
import com.eduplus.repository.RoleRepository;
import com.eduplus.repository.UserRepository;
import com.eduplus.service.EnseignantService;
import com.eduplus.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class EnseignantServiceImpl implements EnseignantService {

    private final EnseignantRepository enseignantRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    @Override
    public EnseignantResponse create(EnseignantRequest request) {
        // Vérifier email unique
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email déjà utilisé");
        }

        // Récupérer le rôle ENSEIGNANT
        Role role = roleRepository.findByNom(Role.RoleName.ENSEIGNANT)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle ENSEIGNANT non trouvé"));

        // Créer l'utilisateur
        User user = User.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .email(request.getEmail())
                .motDePasse(passwordEncoder.encode(request.getMotDePasse()))
                .role(role)
                .build();
        userRepository.save(user);

        // Créer l'enseignant
        Enseignant enseignant = Enseignant.builder()
                .specialite(request.getSpecialite())
                .user(user)
                .build();
        enseignantRepository.save(enseignant);

        return mapToResponse(enseignant);
    }

    @Override
    public EnseignantResponse findById(Long id) {
        Enseignant enseignant = enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
        return mapToResponse(enseignant);
    }

    @Override
    public Page<EnseignantResponse> findAll(Pageable pageable) {
        return enseignantRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public EnseignantResponse update(Long id, EnseignantRequest request) {
        Enseignant enseignant = enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));

        enseignant.setSpecialite(request.getSpecialite());
        enseignant.getUser().setNom(request.getNom());
        enseignant.getUser().setPrenom(request.getPrenom());
        enseignantRepository.save(enseignant);

        return mapToResponse(enseignant);
    }

    @Override
    public void delete(Long id) {
        Enseignant enseignant = enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
        enseignantRepository.delete(enseignant);
    }

    @Override
    public EnseignantResponse uploadPhoto(Long id, MultipartFile file) {
        Enseignant enseignant = enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));

        fileStorageService.validateImageFile(file);
        String photoUrl = fileStorageService.storeFile(file, "photos");

        enseignant.getUser().setPhotoUrl(photoUrl);
        enseignantRepository.save(enseignant);

        return mapToResponse(enseignant);
    }

    // Convertir Enseignant → EnseignantResponse
    private EnseignantResponse mapToResponse(Enseignant enseignant) {
        return EnseignantResponse.builder()
                .id(enseignant.getId())
                .nom(enseignant.getUser().getNom())
                .prenom(enseignant.getUser().getPrenom())
                .email(enseignant.getUser().getEmail())
                .specialite(enseignant.getSpecialite())
                .photoUrl(enseignant.getUser().getPhotoUrl())
                .build();
    }
}
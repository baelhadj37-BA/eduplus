package com.eduplus.repository;

import com.eduplus.entity.Enseignant;
import com.eduplus.entity.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InscriptionRepository extends JpaRepository<Inscription, Long> {
    List<Inscription> findByEtudiantId(Long etudiantId);
    List<Inscription> findByCoursId(Long coursId);
    boolean existsByEtudiantIdAndCoursId(Long etudiantId, Long coursId);

    @Repository
    interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
        Optional<Enseignant> findByUserId(Long userId);
    }
}
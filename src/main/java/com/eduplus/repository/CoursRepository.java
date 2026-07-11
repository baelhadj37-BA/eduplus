package com.eduplus.repository;

import com.eduplus.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoursRepository extends JpaRepository<Cours, Long> {
    List<Cours> findByEnseignantId(Long enseignantId);
    boolean existsByTitre(String titre);
}
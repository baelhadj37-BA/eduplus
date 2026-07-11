package com.eduplus.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InscriptionResponse {

    private Long id;
    private LocalDate dateInscription;
    private String statut;
    private String etudiantNom;
    private String etudiantPrenom;
    private String etudiantMatricule;
    private String coursTitre;
    private int coursCredits;
}
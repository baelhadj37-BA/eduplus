package com.eduplus.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnseignantResponse {

    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String specialite;
    private String photoUrl;
}
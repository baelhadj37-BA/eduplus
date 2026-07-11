package com.eduplus.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InscriptionRequest {

    @NotNull(message = "L'id de l'étudiant est obligatoire")
    private Long etudiantId;

    @NotNull(message = "L'id du cours est obligatoire")
    private Long coursId;
}
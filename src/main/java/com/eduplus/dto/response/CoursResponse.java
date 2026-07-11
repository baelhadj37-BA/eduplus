package com.eduplus.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CoursResponse {

    private Long id;
    private String titre;
    private String description;
    private int credits;
    private String enseignantNom;
    private String enseignantPrenom;
}
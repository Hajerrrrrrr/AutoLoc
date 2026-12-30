package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;

/** Résultat de la requête JPQL « chiffre d'affaires par agence ». */
public record ChiffreAffairesAgenceDTO(
        Long idAgence,
        String nomAgence,
        BigDecimal chiffreAffaires
) {
}

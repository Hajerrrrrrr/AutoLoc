package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AffectationContratRequestDTO(
        @NotNull(message = "La date de signature est obligatoire")
        LocalDate dateSignature,

        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin
) {
}

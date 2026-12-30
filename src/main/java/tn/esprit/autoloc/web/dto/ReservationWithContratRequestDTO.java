package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservationWithContratRequestDTO(
        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,

        @NotNull(message = "Le véhicule est obligatoire")
        Long vehiculeId,

        Long clientId,

        @NotNull(message = "La date de signature est obligatoire")
        LocalDate dateSignature,

        @Positive(message = "Le montant total doit être strictement positif")
        @Digits(integer = 8, fraction = 2, message = "Le montant total : 8 chiffres et 2 décimales au maximum")
        BigDecimal montantTotal
) {
}

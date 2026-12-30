package tn.esprit.autoloc.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ContratRequestDTO(
        @NotNull(message = "La date de signature est obligatoire")
        LocalDate dateSignature,

        @NotNull(message = "Le montant total est obligatoire")
        @Positive(message = "Le montant total doit être strictement positif")
        @Digits(integer = 8, fraction = 2, message = "Le montant total : 8 chiffres et 2 décimales au maximum")
        BigDecimal montantTotal,

        @NotNull(message = "L'indicateur de validité est obligatoire")
        Boolean valide,

        @NotNull(message = "La réservation est obligatoire")
        Long reservationId,

        @Valid List<PaiementRequestDTO> paiements
) {
}

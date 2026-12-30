package tn.esprit.autoloc.web.dto;

/** Résultat de la requête JPQL « top clients par nombre de réservations ». */
public record TopClientDTO(
        Long idClient,
        String nom,
        String prenom,
        Long nombreReservations
) {
}

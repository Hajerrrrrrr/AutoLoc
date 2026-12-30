package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    // Utilisée par le scheduler (atelier 6) : contrats dont la réservation se termine entre deux dates, hors un statut.
    List<Contrat> findByReservationDateFinBetweenAndReservationStatutNot(
            LocalDate debut, LocalDate fin, StatutReservation statutExclu);

    // ---------- Requêtes keyword (atelier 7) ----------

    // 1. Contrats d'un client à partir de son nom et de son prénom (contrat -> réservation -> client)
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);

    // ---------- Requêtes JPQL (atelier 7) ----------

    // 3. Contrats valides arrivant à échéance entre deux dates (la fin du contrat = la fin de sa réservation)
    @Query("""
            select c from Contrat c
            join c.reservation r
            where c.valide = true
              and r.dateFin between :debut and :limite
            order by r.dateFin asc
            """)
    List<Contrat> findContratsArrivantAEcheance(@Param("debut") LocalDate debut,
                                                @Param("limite") LocalDate limite);

    // 2. Chiffre d'affaires par agence (contrat -> réservation -> véhicule -> agence)
    @Query("""
            select new tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO(a.idAgence, a.nom, sum(c.montantTotal))
            from Contrat c
            join c.reservation r
            join r.vehicule v
            join v.agence a
            group by a.idAgence, a.nom
            order by sum(c.montantTotal) desc
            """)
    List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence();
}

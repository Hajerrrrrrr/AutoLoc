package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.web.dto.TopClientDTO;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    // Utilisée par le scheduler (atelier 6)
    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);

    // ---------- Requête keyword (atelier 7) ----------

    // 2. Réservations d'un client pour un véhicule, dont la date de fin est comprise entre deux dates,
    //    triées par date de fin décroissante
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate debut, LocalDate fin);

    // ---------- Requête JPQL (atelier 7) ----------

    // 4. Top clients par nombre de réservations (on limite à 5 avec un Pageable : PageRequest.of(0, 5))
    @Query("""
            select new tn.esprit.autoloc.web.dto.TopClientDTO(cl.idClient, cl.nom, cl.prenom, count(r))
            from Reservation r
            join r.client cl
            group by cl.idClient, cl.nom, cl.prenom
            order by count(r) desc, cl.nom asc
            """)
    List<TopClientDTO> findTopClients(Pageable pageable);
}

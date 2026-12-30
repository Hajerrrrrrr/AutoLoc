package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    List<Vehicule> findByStatut(StatutVehicule statut);

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    // ---------- Requête JPQL (atelier 7) ----------

    // 1. Véhicules disponibles pour une ville, une catégorie et une période :
    //    on exclut les véhicules en maintenance et ceux ayant une réservation (non annulée) qui chevauche la période.
    //    Deux périodes se chevauchent si : debutReservation <= finDemandee ET finReservation >= debutDemande.
    @Query("""
            select v from Vehicule v
            where lower(v.agence.ville) = lower(:ville)
              and v.categorie = :categorie
              and v.statut <> :statutVehiculeExclu
              and not exists (
                    select r.idReservation from Reservation r
                    where r.vehicule = v
                      and r.statut <> :statutReservationExclu
                      and r.dateDebut <= :fin
                      and r.dateFin >= :debut)
            """)
    List<Vehicule> findVehiculesDisponibles(@Param("ville") String ville,
                                            @Param("categorie") CategorieVehicule categorie,
                                            @Param("debut") LocalDate debut,
                                            @Param("fin") LocalDate fin,
                                            @Param("statutVehiculeExclu") StatutVehicule statutVehiculeExclu,
                                            @Param("statutReservationExclu") StatutReservation statutReservationExclu);
}
